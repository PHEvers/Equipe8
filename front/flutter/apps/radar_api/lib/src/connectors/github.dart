import 'dart:convert';

import 'package:http/http.dart' as http;

import '../util/http.dart';

/// Pull request já mesclado, como o Radar precisa dele.
class MergedPr {
  MergedPr({
    required this.number,
    required this.title,
    required this.author,
    required this.mergedAt,
    required this.labels,
    required this.url,
  });

  final int number;
  final String title;
  final String author;
  final DateTime mergedAt;
  final List<String> labels;
  final String url;
}

/// Leitura de PRs do GitHub pela API REST (GET /repos/{owner}/{repo}/pulls).
/// Usa o token do servidor (`GITHUB_TOKEN`); ele nunca vai para o app.
class GithubConnector {
  GithubConnector({required this.token, http.Client? client}) : _http = client ?? http.Client();

  final String token;
  final http.Client _http;

  static final RegExp _repoPattern = RegExp(r'^[A-Za-z0-9_.-]+/[A-Za-z0-9_.-]+$');

  static bool isRepo(String value) => _repoPattern.hasMatch(value);

  Map<String, String> get _headers => {
        'accept': 'application/vnd.github+json',
        'authorization': 'Bearer $token',
        'x-github-api-version': '2022-11-28',
        'user-agent': 'radar-novacode',
      };

  Future<List<MergedPr>> mergedPullRequests(String repo, {DateTime? since}) async {
    if (!isRepo(repo)) {
      throw ApiError.unprocessable('Use o formato dono/repositório (ex.: novacode/financeiro).', 'invalid_repo');
    }
    final uri = Uri.https('api.github.com', '/repos/$repo/pulls', {
      'state': 'closed',
      'sort': 'updated',
      'direction': 'desc',
      'per_page': '50',
    });
    final http.Response res;
    try {
      res = await _http.get(uri, headers: _headers).timeout(const Duration(seconds: 20));
    } catch (_) {
      throw ApiError(502, 'github_unreachable', 'Não foi possível falar com o GitHub agora.');
    }
    if (res.statusCode == 404) {
      throw ApiError(404, 'repo_not_found', 'Repositório não encontrado ou sem acesso para o token do servidor.');
    }
    if (res.statusCode == 401 || res.statusCode == 403) {
      throw ApiError(502, 'github_denied', 'O GitHub recusou o token do servidor (confira GITHUB_TOKEN e as permissões).');
    }
    if (res.statusCode != 200) {
      throw ApiError(502, 'github_error', 'O GitHub respondeu com erro ${res.statusCode}.');
    }
    final decoded = jsonDecode(res.body);
    if (decoded is! List) return const [];
    final out = <MergedPr>[];
    for (final e in decoded) {
      if (e is! Map) continue;
      final merged = DateTime.tryParse('${e['merged_at'] ?? ''}');
      if (merged == null) continue;
      if (since != null && !merged.isAfter(since)) continue;
      final user = e['user'];
      final labels = e['labels'];
      out.add(MergedPr(
        number: (e['number'] as num).toInt(),
        title: '${e['title']}',
        author: user is Map ? '${user['login']}'.toLowerCase() : '',
        mergedAt: merged.toUtc(),
        labels: [
          if (labels is List)
            for (final l in labels)
              if (l is Map && l['name'] is String) (l['name'] as String).toLowerCase(),
        ],
        url: '${e['html_url'] ?? ''}',
      ));
    }
    return out;
  }
}
