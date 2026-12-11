import 'package:http/http.dart' as http;
import 'package:radar_core/radar_core.dart';
import 'package:shelf/shelf.dart';
import 'package:shelf_router/shelf_router.dart';

import '../auth/guard.dart';
import '../connectors/github.dart';
import '../context.dart';
import '../domain/delivery_text.dart';
import '../domain/users.dart';
import '../store/db.dart';
import '../util/clock.dart';
import '../util/http.dart';
import '../util/ids.dart';

/// Fontes de dados (GitHub, Jira, Planilha), sincronização e ingestão.
class SourcesRoutes {
  SourcesRoutes(this.ctx, {http.Client? client}) : _client = client;

  final ApiContext ctx;
  final http.Client? _client;

  Db get db => ctx.db;

  GithubConnector? get _github {
    final token = ctx.config.githubToken;
    return token == null ? null : GithubConnector(token: token, client: _client);
  }

  Router get router {
    final r = Router();
    r.get('/sources', _list);
    r.post('/sources/preview', _preview);
    r.post('/sources', _create);
    r.post('/sources/<id>/sync', _sync);
    r.post('/sources/<id>/alert', _alert);
    return r;
  }

  /// Rotas públicas (não usam login de pessoa): entrada de eventos por chave.
  Router get ingestRouter {
    final r = Router();
    r.post('/deliveries', _ingest);
    return r;
  }

  // ------------------------------------------------------------- lista
  static String health(String? syncedAt, DateTime now) {
    final t = parseIso(syncedAt);
    if (t == null) return 'never';
    return now.difference(t) > const Duration(days: 2) ? 'stale' : 'ok';
  }

  DocMap _sourceJson(DocMap s, DateTime now) {
    final unit = db.units.byId(s.strOrNull('unitId'));
    final tool = SourceTool.parse(s.strOrNull('tool'));
    return <String, Object?>{
      'id': s.id,
      'unitId': s.str('unitId'),
      'unitName': unit?.str('name') ?? '',
      'tool': tool.wire,
      'toolLabel': tool.label,
      'address': s.str('address'),
      'reads': s.str('reads'),
      'lastSyncAt': s.strOrNull('lastSyncAt'),
      'health': health(s.strOrNull('lastSyncAt'), now),
      'eventsToday': s.integer('eventsToday'),
      'demo': s.flag('demo'),
      'mapping': s.docs('mapping'),
    };
  }

  Response _list(Request request) {
    final p = requireRead(request, Feature.sources);
    final scope = visibleUnitIds(db, p.user);
    final now = ctx.clock.now();
    final items = [for (final s in db.sources.all) if (scope.contains(s.str('unitId'))) s];
    final rows = [for (final s in items) _sourceJson(s, now)]
      ..sort((a, b) => (a['unitName']! as String).compareTo(b['unitName']! as String));
    final stale = rows.where((r) => r['health'] != 'ok').toList();
    final fresh = rows.where((r) {
      final t = parseIso(r['lastSyncAt']);
      return t != null && now.difference(t) < const Duration(hours: 6);
    }).length;
    final meta = db.settings.byId('meta') ?? <String, Object?>{};
    final settings = db.settings.byId('app') ?? <String, Object?>{};
    return jsonOk({
      'items': rows,
      'kpis': {
        'connected': rows.length,
        'syncedNow': fresh,
        'late': stale.length,
        'lateLabel': stale.isEmpty ? null : stale.first['lastSyncAt'],
        'eventsToday': rows.fold<int>(0, (a, r) => a + (r['eventsToday']! as int)),
        'summariesToday': meta.integer('summariesToday'),
      },
      'ai': _aiSettings(settings),
      'githubConfigured': ctx.config.githubToken != null,
      'canEdit': Permissions.canWrite(p.role, Feature.sources),
    });
  }

  static DocMap _aiSettings(DocMap s) => {
        'aiSummaries': s.flag('aiSummaries', true),
        'aiOverlaps': s.flag('aiOverlaps', true),
        'autoPublish': s.flag('autoPublish', true),
        'autoPublishHours': s.integer('autoPublishHours', 24),
        'hideMaintenance': s.flag('hideMaintenance', true),
      };

  // ------------------------------------------------------- assistente
  Future<Response> _preview(Request request) async {
    final p = requireWrite(request, Feature.sources);
    final body = await readJson(request);
    final tool = SourceTool.parse(body.optString('tool', max: 20));
    final address = body.reqString('address', max: 200);
    final unitId = body.reqString('unitId', max: 60);
    if (!visibleUnitIds(db, p.user).contains(unitId)) throw ApiError.forbidden();
    final targets = [
      for (final i in db.initiatives.all)
        if (i.str('unitId') == unitId) {'id': i.id, 'name': i.str('name')},
    ];
    final gh = _github;
    if (tool == SourceTool.github && gh != null) {
      final prs = await gh.mergedPullRequests(address);
      final counts = <String, int>{};
      for (final pr in prs) {
        for (final l in pr.labels) {
          counts[l] = (counts[l] ?? 0) + 1;
        }
      }
      return jsonOk({
        'demo': false,
        'found': prs.length,
        'keys': [for (final e in counts.entries) {'key': e.key, 'count': e.value}],
        'targets': targets,
        'message': prs.isEmpty
            ? 'Repositório encontrado, mas sem PRs mesclados recentes.'
            : '${prs.length} PRs mesclados recentes. As etiquetas abaixo podem ser ligadas a iniciativas.',
      });
    }
    return jsonOk({
      'demo': true,
      'found': 0,
      'keys': <Object>[],
      'targets': targets,
      'message': tool == SourceTool.github
          ? 'Modo demonstração: defina GITHUB_TOKEN no servidor para ler o repositório de verdade.'
          : 'Modo demonstração: ${tool.label} entra por ingestão (POST /v1/ingest/deliveries). Veja o README.',
    });
  }

  Future<Response> _create(Request request) async {
    final p = requireWrite(request, Feature.sources);
    final body = await readJson(request);
    final unitId = body.reqString('unitId', max: 60);
    if (db.units.byId(unitId) == null) throw ApiError.unprocessable('Unidade inválida.', 'invalid_unit');
    if (!visibleUnitIds(db, p.user).contains(unitId)) throw ApiError.forbidden();
    final tool = SourceTool.parse(body.optString('tool', max: 20));
    final address = body.reqString('address', max: 200);
    if (tool == SourceTool.github && ctx.config.githubToken != null && !GithubConnector.isRepo(address)) {
      throw ApiError.unprocessable('Use o formato dono/repositório.', 'invalid_repo');
    }
    final mapping = <Map<String, Object?>>[];
    for (final m in (body['mapping'] as List? ?? const [])) {
      if (m is Map && m['key'] is String && m['initiativeId'] is String) {
        final init = db.initiatives.byId(m['initiativeId'] as String);
        if (init == null || init.str('unitId') != unitId) {
          throw ApiError.unprocessable('Iniciativa inválida no mapeamento.', 'invalid_mapping');
        }
        mapping.add({'key': (m['key'] as String).toLowerCase(), 'initiativeId': init.id});
      }
    }
    final source = <String, Object?>{
      'id': newId('s_'),
      'unitId': unitId,
      'tool': tool.wire,
      'address': address,
      'reads': switch (tool) {
        SourceTool.github => 'commits, PRs e merges',
        SourceTool.jira => 'tickets e mudanças de status',
        SourceTool.sheet => 'linhas alteradas',
      },
      'lastSyncAt': null,
      'eventsToday': 0,
      'connected': true,
      'demo': !(tool == SourceTool.github && ctx.config.githubToken != null),
      'mapping': mapping,
      'createdAt': isoUtc(ctx.clock.now()),
    };
    await db.sources.put(source);
    return jsonOk(_sourceJson(source, ctx.clock.now()), status: 201);
  }

  // ----------------------------------------------------- sincronização
  DocMap _visibleSource(Request request, String id, {bool write = false}) {
    final p = write ? requireWrite(request, Feature.sources) : requireRead(request, Feature.sources);
    final s = db.sources.byId(id);
    if (s == null || !visibleUnitIds(db, p.user).contains(s.str('unitId'))) {
      throw ApiError.notFound('Fonte não encontrada.');
    }
    return s;
  }

  Future<Response> _sync(Request request, String id) async {
    final s = _visibleSource(request, id, write: true);
    final now = ctx.clock.now();
    var imported = 0;
    var demo = true;
    final gh = _github;
    if (s.str('tool') == 'github' && gh != null && GithubConnector.isRepo(s.str('address'))) {
      demo = false;
      final since = parseIso(s['lastSyncAt']);
      final prs = await gh.mergedPullRequests(s.str('address'), since: since);
      imported = await _importPrs(s, prs);
    }
    s['lastSyncAt'] = isoUtc(now);
    s['demo'] = demo;
    await db.sources.put(s);
    final unit = db.units.byId(s.strOrNull('unitId'));
    if (unit != null) {
      unit['syncedAt'] = isoUtc(now);
      await db.units.put(unit);
    }
    return jsonOk({
      'source': _sourceJson(s, now),
      'imported': imported,
      'demo': demo,
      'message': demo
          ? 'Modo demonstração: a hora da leitura foi atualizada, mas nenhum dado novo foi buscado.'
          : '$imported ${imported == 1 ? 'entrega nova' : 'entregas novas'} importada${imported == 1 ? '' : 's'}.',
    });
  }

  Future<int> _importPrs(DocMap source, List<MergedPr> prs) async {
    final mapping = source.docs('mapping');
    final settings = db.settings.byId('app') ?? <String, Object?>{};
    final hideMaint = settings.flag('hideMaintenance', true);
    var count = 0;
    for (final pr in prs) {
      String? initiativeId;
      for (final m in mapping) {
        if (pr.labels.contains(m.str('key'))) {
          initiativeId = m.str('initiativeId');
          break;
        }
      }
      if (initiativeId == null) continue;
      final deliveryId = 'gh_${source.str('address').replaceAll('/', '_')}_${pr.number}';
      if (db.deliveries.byId(deliveryId) != null) continue;
      final author = db.users.firstWhere((u) => u.str('githubLogin').toLowerCase() == pr.author);
      final maintenance = isMaintenance(pr.title);
      await db.deliveries.put(<String, Object?>{
        'id': deliveryId,
        'initiativeId': initiativeId,
        'title': plainSummary(pr.title),
        'commit': pr.title,
        'pr': pr.number,
        'url': pr.url,
        'authorId': author?.id,
        'state': maintenance && hideMaint ? 'hidden' : 'pending',
        'maintenance': maintenance,
        'aiSuggested': false,
        'createdAt': isoUtc(pr.mergedAt),
      });
      final init = db.initiatives.byId(initiativeId);
      if (init != null) {
        init['deliveries'] = init.integer('deliveries') + 1;
        init['lastDeliveryAt'] = isoUtc(pr.mergedAt);
        await db.initiatives.put(init);
      }
      count++;
    }
    source['eventsToday'] = source.integer('eventsToday') + count;
    return count;
  }

  Future<Response> _alert(Request request, String id) async {
    final s = _visibleSource(request, id, write: true);
    final p = principalOf(request);
    final unit = db.units.byId(s.strOrNull('unitId'));
    final sent = await ctx.notifier.send(
      event: 'source',
      title: 'Fonte sem atualização: ${unit?.str('name') ?? ''}',
      body: '${SourceTool.parse(s.strOrNull('tool')).label} · ${s.str('address')}',
      link: '/fontes',
      roles: {UserRole.gestao, UserRole.po},
      unitIds: {s.str('unitId')},
      exceptUserId: p.id,
    );
    return jsonOk({'notified': sent});
  }

  // ----------------------------------------------------------- ingestão
  Future<Response> _ingest(Request request) async {
    final key = ctx.config.ingestApiKey;
    if (key == null) {
      throw ApiError(503, 'ingest_disabled', 'A ingestão está desligada (defina INGEST_API_KEY).');
    }
    final given = request.headers['x-api-key'] ?? '';
    if (!constantTimeEquals(sha256Hex(given), sha256Hex(key))) {
      throw ApiError(401, 'invalid_api_key', 'Chave de API inválida.');
    }
    final body = await readJson(request);
    final items = body['items'];
    if (items is! List || items.isEmpty || items.length > 100) {
      throw ApiError.unprocessable('Envie de 1 a 100 itens em "items".', 'invalid_items');
    }
    final settings = db.settings.byId('app') ?? <String, Object?>{};
    final hideMaint = settings.flag('hideMaintenance', true);
    var created = 0;
    var skipped = 0;
    for (final raw in items) {
      if (raw is! Map) {
        skipped++;
        continue;
      }
      final item = raw.cast<String, Object?>();
      final externalId = item.optString('externalId', max: 120);
      final title = item.optString('title', max: 400);
      final initiativeRef = item.optString('initiative', max: 160);
      if (externalId == null || title == null || initiativeRef == null) {
        skipped++;
        continue;
      }
      final init = db.initiatives.byId(initiativeRef) ??
          db.initiatives.firstWhere((i) => i.str('name').toLowerCase() == initiativeRef.toLowerCase());
      final id = 'ing_${sha256Hex(externalId).substring(0, 16)}';
      if (init == null || db.deliveries.byId(id) != null) {
        skipped++;
        continue;
      }
      final authorRef = (item.optString('author', max: 120) ?? '').toLowerCase();
      final author = db.users.firstWhere((u) =>
          u.str('username') == authorRef || u.str('email') == authorRef || u.str('githubLogin').toLowerCase() == authorRef);
      final at = parseIso(item['at']) ?? ctx.clock.now();
      final raw0 = item.optString('commit', max: 400) ?? title;
      final maintenance = item.optBool('maintenance') ?? isMaintenance(raw0);
      await db.deliveries.put(<String, Object?>{
        'id': id,
        'initiativeId': init.id,
        'title': title,
        'commit': raw0,
        'pr': item.optInt('pr'),
        'authorId': author?.id,
        'state': maintenance && hideMaint ? 'hidden' : 'pending',
        'maintenance': maintenance,
        'aiSuggested': false,
        'createdAt': isoUtc(at),
      });
      init['deliveries'] = init.integer('deliveries') + 1;
      init['lastDeliveryAt'] = isoUtc(at);
      await db.initiatives.put(init);
      created++;
    }
    final sourceId = body.optString('sourceId', max: 60);
    final source = sourceId == null ? null : db.sources.byId(sourceId);
    if (source != null) {
      source['lastSyncAt'] = isoUtc(ctx.clock.now());
      source['eventsToday'] = source.integer('eventsToday') + created;
      await db.sources.put(source);
    }
    return jsonOk({'created': created, 'skipped': skipped}, status: 201);
  }
}
