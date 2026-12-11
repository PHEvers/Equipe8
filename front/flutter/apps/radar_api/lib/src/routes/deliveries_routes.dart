import 'package:radar_core/radar_core.dart';
import 'package:shelf/shelf.dart';
import 'package:shelf_router/shelf_router.dart';

import '../auth/guard.dart';
import '../context.dart';
import '../store/db.dart';
import '../util/clock.dart';
import '../util/http.dart';

/// "Minhas entregas": o dev revisa o que a IA resumiu antes de publicar.
class DeliveriesRoutes {
  DeliveriesRoutes(this.ctx);

  final ApiContext ctx;

  Db get db => ctx.db;

  Router get router {
    final r = Router();
    r.get('/deliveries', _list);
    r.post('/deliveries/<id>/publish', _publish);
    r.post('/deliveries/<id>/hide', _hide);
    r.patch('/deliveries/<id>', _edit);
    r.get('/me/connections', _connections);
    return r;
  }

  DocMap deliveryJson(DocMap d) {
    final init = db.initiatives.byId(d.strOrNull('initiativeId'));
    return <String, Object?>{
      'id': d.id,
      'text': d.str('title'),
      'commit': d.str('commit'),
      'pr': d['pr'],
      'files': d['files'],
      'additions': d['additions'],
      'deletions': d['deletions'],
      'state': DeliveryState.parse(d.strOrNull('state')).wire,
      'stateLabel': DeliveryState.parse(d.strOrNull('state')).label,
      'maintenance': d.flag('maintenance'),
      'aiSuggested': d.flag('aiSuggested'),
      'initiativeId': d.strOrNull('initiativeId'),
      'initiativeName': init?.str('name') ?? '',
      'createdAt': d.str('createdAt'),
      'publishedAt': d.strOrNull('publishedAt'),
      'url': d.strOrNull('url'),
    };
  }

  DocMap _mine(Request request, String id) {
    final p = requireRead(request, Feature.myDeliveries);
    final d = db.deliveries.byId(id);
    if (d == null || d.str('authorId') != p.id) throw ApiError.notFound('Entrega não encontrada.');
    return d;
  }

  Response _list(Request request) {
    final p = requireRead(request, Feature.myDeliveries);
    final q = request.url.queryParameters;
    final now = ctx.clock.now();
    final mine = [for (final d in db.deliveries.all) if (d.str('authorId') == p.id) d]
      ..sort((a, b) => b.str('createdAt').compareTo(a.str('createdAt')));

    final weekAgo = now.subtract(const Duration(days: 7));
    bool inWeek(DocMap d) => (parseIso(d['createdAt']) ?? now).isAfter(weekAgo);

    var items = mine;
    final initiative = q['initiativeId'];
    if (initiative != null && initiative.isNotEmpty) {
      items = items.where((d) => d.str('initiativeId') == initiative).toList();
    }
    if (q['range'] == 'week') items = items.where(inWeek).toList();
    final tab = q['tab'] ?? 'review';
    final shown = switch (tab) {
      'published' => items.where((d) => d.str('state') == 'published').toList(),
      'all' => items,
      _ => items.where((d) => d.str('state') == 'pending' || d.str('state') == 'editing').toList(),
    };
    final pending = mine.where((d) => d.str('state') == 'pending').length;
    final weekCount = mine.where(inWeek).length;
    final aiThisWeek = mine.where((d) => inWeek(d) && d.flag('aiSuggested')).length;
    final initiatives = {
      for (final d in mine)
        if (d.strOrNull('initiativeId') != null) d.str('initiativeId'): db.initiatives.byId(d.str('initiativeId'))?.str('name') ?? '',
    };
    return jsonOk({
      'items': [for (final d in shown) deliveryJson(d)],
      'counts': {
        'review': mine.where((d) => d.str('state') == 'pending' || d.str('state') == 'editing').length,
        'published': mine.where((d) => d.str('state') == 'published').length,
        'all': mine.length,
      },
      'kpis': {
        'week': weekCount,
        'published': mine.where((d) => d.str('state') == 'published').length,
        'pending': pending,
        'hidden': mine.where((d) => d.str('state') == 'hidden').length,
        // Estimativa: 15 minutos poupados por resumo escrito pela IA.
        'savedHoursPerWeek': (aiThisWeek * 15 / 60 * 10).round() / 10,
      },
      'initiatives': [for (final e in initiatives.entries) {'id': e.key, 'name': e.value}],
      'user': {'name': p.user.str('name'), 'unitNames': [
        for (final id in p.user.strings('unitIds'))
          if (db.units.byId(id) != null) db.units.byId(id)!.str('name'),
      ]},
    });
  }

  Future<Response> _publish(Request request, String id) async {
    final d = _mine(request, id);
    final p = principalOf(request);
    final body = await readJson(request);
    final text = body.optString('text', max: 400);
    if (text != null) d['title'] = text;
    if (d.str('title').trim().isEmpty) {
      throw ApiError.unprocessable('Escreva a frase que a diretoria vai ler.', 'missing_text');
    }
    if (d.str('state') != 'published') {
      await ctx.gamification.award(p.user, 'published', 10);
    }
    d['state'] = DeliveryState.published.wire;
    d['publishedAt'] = isoUtc(ctx.clock.now());
    await db.deliveries.put(d);
    return jsonOk(deliveryJson(d));
  }

  Future<Response> _hide(Request request, String id) async {
    final d = _mine(request, id);
    d['state'] = DeliveryState.hidden.wire;
    await db.deliveries.put(d);
    return jsonOk(deliveryJson(d));
  }

  Future<Response> _edit(Request request, String id) async {
    final d = _mine(request, id);
    final body = await readJson(request);
    final text = body.reqString('text', max: 400);
    d['title'] = text;
    d['aiSuggested'] = false;
    await db.deliveries.put(d);
    return jsonOk(deliveryJson(d));
  }

  Response _connections(Request request) {
    final p = requireRead(request, Feature.myDeliveries);
    final unitIds = p.user.strings('unitIds').toSet();
    final sources = [for (final s in db.sources.all) if (unitIds.contains(s.str('unitId'))) s];
    final out = <Map<String, Object?>>[];
    for (final tool in [SourceTool.github, SourceTool.jira]) {
      final s = sources.where((x) => x.str('tool') == tool.wire).toList();
      out.add({
        'tool': tool.wire,
        'label': tool.label,
        'connected': s.isNotEmpty,
        'address': s.isEmpty ? null : s.first.str('address'),
      });
    }
    return jsonOk({'items': out, 'githubLogin': p.user.str('githubLogin')});
  }
}
