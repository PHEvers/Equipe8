import 'package:radar_core/radar_core.dart';
import 'package:shelf/shelf.dart';
import 'package:shelf_router/shelf_router.dart';

import '../ai/ai_service.dart';
import '../auth/guard.dart';
import '../context.dart';
import '../domain/users.dart';
import '../store/db.dart';
import '../util/clock.dart';
import '../util/http.dart';
import '../util/ids.dart';

/// Rotas que usam IA. Cada pessoa tem um limite de chamadas por minuto.
class AiRoutes {
  AiRoutes(this.ctx, this.ai);

  final ApiContext ctx;
  final AiService ai;
  final Map<String, List<DateTime>> _calls = {};

  Db get db => ctx.db;

  Router get router {
    final r = Router();
    r.get('/ai/status', _status);
    r.post('/ai/ask', _ask);
    r.post('/deliveries/<id>/suggest', _suggest);
    r.post('/initiatives/<id>/suggest-action', _suggestAction);
    r.post('/overlaps/detect', _detect);
    return r;
  }

  void _limit(String userId) {
    final now = ctx.clock.now();
    final list = _calls.putIfAbsent(userId, () => <DateTime>[]);
    list.removeWhere((t) => now.difference(t) > const Duration(minutes: 1));
    if (list.length >= 20) {
      throw ApiError(429, 'ai_rate_limited', 'Muitas perguntas seguidas. Aguarde um minuto.');
    }
    list.add(now);
  }

  Map<String, Object?> _json(AiAnswer a) => {
        'text': a.text,
        'provider': a.provider,
        'fallback': a.fallback,
      };

  Response _status(Request request) {
    principalOf(request);
    return jsonOk({
      'provider': ai.providerName,
      'remoteConfigured': ai.remoteConfigured,
      'enabled': ai.enabled,
      'model': switch (ctx.config.aiProvider) {
        'gemini' => ctx.config.geminiModel,
        'openai' => ctx.config.openaiModel,
        _ => null,
      },
    });
  }

  Future<Response> _ask(Request request) async {
    final p = principalOf(request);
    _limit(p.id);
    final body = await readJson(request);
    final question = body.reqString('question', max: 400);
    final answer = await ai.ask(question, visibleUnitIds(db, p.user), ctx.clock.now());
    return jsonOk(_json(answer));
  }

  Future<Response> _suggest(Request request, String id) async {
    final p = requireRead(request, Feature.myDeliveries);
    _limit(p.id);
    final d = db.deliveries.byId(id);
    if (d == null || d.str('authorId') != p.id) throw ApiError.notFound('Entrega não encontrada.');
    final init = db.initiatives.byId(d.strOrNull('initiativeId'));
    final answer = await ai.summarizeDelivery(
      commit: d.str('commit').isEmpty ? d.str('title') : d.str('commit'),
      initiative: init?.str('name') ?? '',
    );
    return jsonOk(_json(answer));
  }

  Future<Response> _suggestAction(Request request, String id) async {
    final p = requireRead(request, Feature.risks);
    _limit(p.id);
    final i = db.initiatives.byId(id);
    if (i == null || !visibleUnitIds(db, p.user).contains(i.str('unitId'))) {
      throw ApiError.notFound('Iniciativa não encontrada.');
    }
    return jsonOk(_json(await ai.suggestRiskAction(i)));
  }

  /// Procura pares de iniciativas parecidas em unidades diferentes.
  Future<Response> _detect(Request request) async {
    final p = requireWrite(request, Feature.overlaps);
    _limit(p.id);
    final settings = db.settings.byId('app') ?? <String, Object?>{};
    if (!settings.flag('aiOverlaps', true)) {
      throw ApiError.unprocessable('A detecção de sobreposições está desligada nos ajustes.', 'disabled');
    }
    final inits = db.initiatives.where((i) => i.str('status') != 'concluida');
    final existing = <String>{
      for (final o in db.overlaps.all) _pair(o.str('aId'), o.str('bId')),
    };
    String text(DocMap i) => '${i.str('name')} ${i.strings('scope').join(' ')}';
    final found = <DocMap>[];
    for (var x = 0; x < inits.length; x++) {
      for (var y = x + 1; y < inits.length; y++) {
        final a = inits[x];
        final b = inits[y];
        if (a.str('unitId') == b.str('unitId')) continue;
        if (existing.contains(_pair(a.id, b.id))) continue;
        final pct = TextSimilarity.percent(text(a), text(b));
        if (pct < 50) continue;
        final sharedItems = a
            .strings('scope')
            .where((s) => b.strings('scope').any((o) => TextSimilarity.percent(s, o) >= 60))
            .length;
        final explanation = await ai.explainOverlap(
          aName: a.str('name'),
          aUnit: db.units.byId(a.strOrNull('unitId'))?.str('name') ?? '',
          aScope: a.strings('scope'),
          bName: b.str('name'),
          bUnit: db.units.byId(b.strOrNull('unitId'))?.str('name') ?? '',
          bScope: b.strings('scope'),
          similarity: pct,
        );
        final overlap = <String, Object?>{
          'id': newId('o_'),
          'aId': a.id,
          'bId': b.id,
          'similarity': pct,
          'shared': sharedItems,
          'total': a.strings('scope').length > b.strings('scope').length
              ? a.strings('scope').length
              : b.strings('scope').length,
          'status': pct >= 70 ? 'open' : 'tracking',
          'savingsHours': ((a.integer('hours') < b.integer('hours') ? a.integer('hours') : b.integer('hours')) * pct / 100).round(),
          'sharedText': 'Parecem tratar do mesmo assunto. Juntas, somam {hours} h de esforço.',
          'explanation': explanation.text,
          'leader': db.units.byId(a.strOrNull('unitId'))?.str('name') ?? '',
          'decision': null,
          'createdAt': isoUtc(ctx.clock.now()),
        };
        await db.overlaps.put(overlap);
        found.add(overlap);
        existing.add(_pair(a.id, b.id));
      }
    }
    if (found.isNotEmpty) {
      await ctx.notifier.send(
        event: 'overlap',
        title: '${found.length} nova${found.length == 1 ? '' : 's'} sobreposição${found.length == 1 ? '' : 'ões'} detectada${found.length == 1 ? '' : 's'}',
        body: 'A análise encontrou iniciativas parecidas entre unidades.',
        link: '/painel/sobreposicoes',
        roles: {UserRole.diretoria},
        decision: true,
      );
    }
    return jsonOk({'created': found.length, 'provider': ai.providerName});
  }

  String _pair(String a, String b) => a.compareTo(b) < 0 ? '$a|$b' : '$b|$a';
}
