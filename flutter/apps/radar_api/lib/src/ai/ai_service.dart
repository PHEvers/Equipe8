import 'dart:convert';

import 'package:http/http.dart' as http;
import 'package:radar_core/radar_core.dart';

import '../config.dart';
import '../domain/delivery_text.dart';
import '../domain/metrics.dart';
import '../store/db.dart';

/// Resposta da IA e quem a gerou (`local` = sem chamar serviço externo).
class AiAnswer {
  AiAnswer(this.text, this.provider, {this.fallback = false});

  final String text;
  final String provider;

  /// `true` quando o provedor externo falhou e o texto veio do modo local.
  final bool fallback;
}

/// Um provedor de texto. A chave de API vive só no servidor.
abstract class AiProvider {
  String get name;

  Future<String> generate({required String system, required String prompt, int maxTokens = 400});
}

/// Gemini (Google AI Studio), API REST `generateContent`.
class GeminiProvider implements AiProvider {
  GeminiProvider({required this.apiKey, required this.model, http.Client? client})
      : _http = client ?? http.Client();

  final String apiKey;
  final String model;
  final http.Client _http;

  @override
  String get name => 'gemini';

  @override
  Future<String> generate({required String system, required String prompt, int maxTokens = 400}) async {
    final uri = Uri.https('generativelanguage.googleapis.com', '/v1beta/models/$model:generateContent');
    final res = await _http
        .post(
          uri,
          headers: {'content-type': 'application/json', 'x-goog-api-key': apiKey},
          body: jsonEncode({
            'systemInstruction': {
              'parts': [
                {'text': system},
              ],
            },
            'contents': [
              {
                'role': 'user',
                'parts': [
                  {'text': prompt},
                ],
              },
            ],
            'generationConfig': {'maxOutputTokens': maxTokens, 'temperature': 0.3},
          }),
        )
        .timeout(const Duration(seconds: 25));
    if (res.statusCode != 200) {
      throw StateError('Gemini respondeu ${res.statusCode}');
    }
    final json = jsonDecode(res.body);
    final candidates = json is Map ? json['candidates'] : null;
    if (candidates is List && candidates.isNotEmpty) {
      final content = (candidates.first as Map)['content'];
      final parts = content is Map ? content['parts'] : null;
      if (parts is List && parts.isNotEmpty) {
        final text = (parts.first as Map)['text'];
        if (text is String && text.trim().isNotEmpty) return text.trim();
      }
    }
    throw StateError('Gemini sem texto na resposta');
  }
}

/// Qualquer serviço compatível com `POST {base}/chat/completions`
/// (Groq, OpenRouter, Ollama local, OpenAI...).
class OpenAiCompatibleProvider implements AiProvider {
  OpenAiCompatibleProvider({
    required this.baseUrl,
    required this.apiKey,
    required this.model,
    http.Client? client,
  }) : _http = client ?? http.Client();

  final String baseUrl;
  final String apiKey;
  final String model;
  final http.Client _http;

  @override
  String get name => 'openai';

  @override
  Future<String> generate({required String system, required String prompt, int maxTokens = 400}) async {
    final base = baseUrl.endsWith('/') ? baseUrl.substring(0, baseUrl.length - 1) : baseUrl;
    final res = await _http
        .post(
          Uri.parse('$base/chat/completions'),
          headers: {'content-type': 'application/json', 'authorization': 'Bearer $apiKey'},
          body: jsonEncode({
            'model': model,
            'messages': [
              {'role': 'system', 'content': system},
              {'role': 'user', 'content': prompt},
            ],
            'max_tokens': maxTokens,
            'temperature': 0.3,
          }),
        )
        .timeout(const Duration(seconds: 25));
    if (res.statusCode != 200) {
      throw StateError('Provedor respondeu ${res.statusCode}');
    }
    final json = jsonDecode(res.body);
    final choices = json is Map ? json['choices'] : null;
    if (choices is List && choices.isNotEmpty) {
      final message = (choices.first as Map)['message'];
      final text = message is Map ? message['content'] : null;
      if (text is String && text.trim().isNotEmpty) return text.trim();
    }
    throw StateError('Provedor sem texto na resposta');
  }
}

const String _system =
    'Você é o assistente do Radar, um painel que traduz o trabalho técnico das equipes '
    'para a diretoria. Responda sempre em português do Brasil, com frases curtas, sem jargão '
    'e sem inventar números. Use só os dados fornecidos.';

/// Funções de IA do Radar. Sem chave configurada, tudo funciona em modo
/// local (regras simples), então o app nunca fica parado esperando um serviço.
class AiService {
  AiService({required this.config, required this.db, AiProvider? provider, http.Client? client})
      : _provider = provider ?? _build(config, client);

  final AppConfig config;
  final Db db;
  final AiProvider? _provider;

  static AiProvider? _build(AppConfig c, http.Client? client) {
    switch (c.aiProvider) {
      case 'gemini':
        final key = c.geminiApiKey;
        return key == null ? null : GeminiProvider(apiKey: key, model: c.geminiModel, client: client);
      case 'openai':
        final key = c.openaiApiKey;
        return key == null
            ? null
            : OpenAiCompatibleProvider(
                baseUrl: c.openaiBaseUrl, apiKey: key, model: c.openaiModel, client: client);
      default:
        return null;
    }
  }

  String get providerName => _provider?.name ?? 'local';

  bool get remoteConfigured => _provider != null;

  bool get enabled => (db.settings.byId('app') ?? <String, Object?>{}).flag('aiEnabled', true);

  Future<AiAnswer> _run(String prompt, String Function() local, {int maxTokens = 400}) async {
    final p = _provider;
    if (!enabled || p == null) return AiAnswer(local(), 'local');
    try {
      final text = await p.generate(system: _system, prompt: prompt, maxTokens: maxTokens);
      return AiAnswer(text, p.name);
    } catch (_) {
      return AiAnswer(local(), 'local', fallback: true);
    }
  }

  /// Frase de negócio para uma entrega (commit/PR).
  Future<AiAnswer> summarizeDelivery({required String commit, required String initiative}) {
    return _run(
      'Reescreva a mudança técnica abaixo como UMA frase curta para a diretoria, '
      'no passado, sem termos técnicos.\n'
      'Iniciativa: $initiative\nMudança: $commit\nResponda só com a frase.',
      () => plainSummary(commit),
      maxTokens: 120,
    );
  }

  /// Explica por que duas iniciativas parecem a mesma coisa.
  Future<AiAnswer> explainOverlap({
    required String aName,
    required String aUnit,
    required List<String> aScope,
    required String bName,
    required String bUnit,
    required List<String> bScope,
    required int similarity,
  }) {
    final shared = aScope.where((s) => bScope.any((o) => TextSimilarity.percent(s, o) >= 60)).toList();
    return _run(
      'Duas iniciativas de unidades diferentes parecem sobrepostas ($similarity% de semelhança).\n'
      'A: $aName ($aUnit). Escopo: ${aScope.join('; ')}\n'
      'B: $bName ($bUnit). Escopo: ${bScope.join('; ')}\n'
      'Explique em até 2 frases o que se repete.',
      () => shared.isEmpty
          ? '"$aName" ($aUnit) e "$bName" ($bUnit) têm nomes e objetivos parecidos ($similarity%).'
          : '"$aName" e "$bName" repetem ${shared.length} itens de escopo, como "${shared.first}".',
      maxTokens: 160,
    );
  }

  /// Sugestão de próximo passo para uma iniciativa em risco.
  Future<AiAnswer> suggestRiskAction(DocMap initiative) {
    final risk = initiative['risk'];
    final cause = risk is Map ? '${risk['cause']}' : 'sem causa registrada';
    return _run(
      'Iniciativa "${initiative.str('name')}" está ${InitiativeStatus.parse(initiative.strOrNull('status')).label.toLowerCase()}. '
      'Causa: $cause. Sugira UMA ação objetiva para a gestão, em uma frase.',
      () => risk is Map && risk['action'] is String
          ? '${risk['action']}.'
          : 'Conversar com a equipe e definir uma nova data.',
      maxTokens: 100,
    );
  }

  /// Pergunta livre sobre a carteira, respondida com um resumo dos dados.
  Future<AiAnswer> ask(String question, Set<String> unitIds, DateTime now) {
    final dash = dashboardJson(db, unitIds, now, allUnits: unitIds.length == db.units.length);
    final k = dash['kpis']! as Map<String, Object?>;
    final risks = (dash['risks']! as List).cast<Map<String, Object?>>();
    final overlaps = (dash['overlaps']! as List).cast<Map<String, Object?>>();
    final context = StringBuffer()
      ..writeln('Entregas no período: ${k['deliveries']}')
      ..writeln('Alinhamento estratégico: ${k['alignmentPct']}%')
      ..writeln('Iniciativas no prazo: ${k['onTimePct']}%')
      ..writeln('Em risco ou atrasadas: ${k['atRisk']}')
      ..writeln('Horas investidas: ${k['hours']}')
      ..writeln('Riscos: ${risks.map((r) => '${r['name']} (${r['unitName']}, ${r['statusLabel']})').join('; ')}')
      ..writeln('Sobreposições: ${overlaps.map((o) => '${(o['a']! as Map)['name']} × ${(o['b']! as Map)['name']} ${o['similarity']}%').join('; ')}');
    return _run(
      'Dados do Radar:\n$context\nPergunta: $question\nResponda em até 4 frases usando só estes dados.',
      () {
        final q = question.toLowerCase();
        if (q.contains('risco') || q.contains('atras')) {
          return risks.isEmpty
              ? 'Nenhuma iniciativa em risco ou atrasada agora.'
              : 'Em risco ou atrasadas: ${risks.map((r) => '${r['name']} (${r['unitName']})').join(', ')}.';
        }
        if (q.contains('sobrepos') || q.contains('duplic')) {
          return overlaps.isEmpty
              ? 'Não há sobreposições abertas.'
              : 'Sobreposições abertas: ${overlaps.map((o) => '${(o['a']! as Map)['name']} × ${(o['b']! as Map)['name']} (${o['similarity']}%)').join('; ')}.';
        }
        return 'Foram ${k['deliveries']} entregas, ${k['onTimePct']}% das iniciativas estão no prazo e '
            '${k['alignmentPct']}% ligadas a um objetivo. ${k['atRisk']} pedem atenção.';
      },
      maxTokens: 300,
    );
  }
}
