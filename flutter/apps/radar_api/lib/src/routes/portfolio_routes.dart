import 'package:radar_core/radar_core.dart';
import 'package:shelf/shelf.dart';
import 'package:shelf_router/shelf_router.dart';

import '../auth/guard.dart';
import '../context.dart';
import '../domain/metrics.dart';
import '../auth/auth_service.dart' show Principal;
import '../domain/users.dart';
import '../store/db.dart';
import '../util/clock.dart';
import '../util/http.dart';

/// Painéis, unidades, iniciativas, sobreposições e riscos.
class PortfolioRoutes {
  PortfolioRoutes(this.ctx);

  final ApiContext ctx;

  Db get db => ctx.db;

  Router get router {
    final r = Router();
    r.get('/dashboard', _dashboard);
    r.get('/units', _units);
    r.get('/feed', _feed);
    r.get('/initiatives', _initiatives);
    r.get('/initiatives/<id>', _initiative);
    r.get('/overlaps', _overlaps);
    r.get('/overlaps/<id>', _overlap);
    r.post('/overlaps/<id>/decision', _decide);
    r.post('/overlaps/<id>/track', _track);
    r.get('/risks', _risks);
    return r;
  }

  /// Unidades pedidas (?units=a,b) limitadas ao que a pessoa pode ver.
  Set<String> _scope(Request request, Principal p) {
    final visible = visibleUnitIds(db, p.user);
    final asked = request.url.queryParameters['units'];
    if (asked == null || asked.trim().isEmpty) return visible;
    final wanted = asked.split(',').map((e) => e.trim()).where((e) => e.isNotEmpty).toSet();
    final scope = wanted.intersection(visible);
    if (scope.isEmpty) throw ApiError.forbidden();
    return scope;
  }

  Response _dashboard(Request request) {
    final p = requireRead(request, Feature.dashboard);
    final scope = _scope(request, p);
    final all = scope.length == db.units.length;
    return jsonOk(dashboardJson(db, scope, ctx.clock.now(), allUnits: all));
  }

  Response _units(Request request) {
    final p = principalOf(request);
    final visible = visibleUnitIds(db, p.user);
    final list = [
      for (final u in db.units.all)
        if (visible.contains(u.id))
          {
            'id': u.id,
            'name': u.str('name'),
            'tool': u.str('tool'),
            'address': u.str('address'),
          },
    ]..sort((a, b) => a['name']!.compareTo(b['name']!));
    return jsonOk({'items': list});
  }

  /// Entregas publicadas pelos devs, em linguagem de negócio.
  Response _feed(Request request) {
    final p = requireRead(request, Feature.dashboard);
    final scope = _scope(request, p);
    final q = request.url.queryParameters;
    final limit = (int.tryParse(q['limit'] ?? '') ?? 30).clamp(1, 100).toInt();
    final items = [
      for (final d in db.deliveries.all)
        if (d.str('state') == 'published' &&
            scope.contains(db.initiatives.byId(d.strOrNull('initiativeId'))?.str('unitId')))
          d,
    ]..sort((a, b) => b.str('createdAt').compareTo(a.str('createdAt')));
    return jsonOk({
      'items': [
        for (final d in items.take(limit))
          () {
            final init = db.initiatives.byId(d.strOrNull('initiativeId'));
            final unit = db.units.byId(init?.strOrNull('unitId'));
            return <String, Object?>{
              'id': d.id,
              'text': d.str('title'),
              'initiativeName': init?.str('name') ?? '',
              'unitName': unit?.str('name') ?? '',
              'tool': unit?.str('tool') ?? 'github',
              'at': d.str('createdAt'),
            };
          }(),
      ],
      'total': items.length,
    });
  }

  // ------------------------------------------------------ iniciativas
  Response _initiatives(Request request) {
    final p = requireRead(request, Feature.initiatives);
    final scope = _scope(request, p);
    final q = request.url.queryParameters;
    final now = ctx.clock.now();

    var items = initiativesIn(db, scope);
    final goal = q['goal'];
    if (goal != null && goal.isNotEmpty) {
      items = items.where((i) => (i.strOrNull('goalId') ?? 'none') == goal).toList();
    }
    final text = (q['q'] ?? '').trim().toLowerCase();
    if (text.isNotEmpty) {
      items = items.where((i) => i.str('name').toLowerCase().contains(text)).toList();
    }
    final counts = <String, int>{};
    for (final i in items) {
      counts[i.str('status')] = (counts[i.str('status')] ?? 0) + 1;
    }
    final status = q['status'];
    if (status != null && status.isNotEmpty) {
      items = items.where((i) => i.str('status') == status).toList();
    }

    final sort = q['sort'] ?? 'due';
    int cmp(DocMap a, DocMap b) {
      switch (sort) {
        case 'name':
          return a.str('name').compareTo(b.str('name'));
        case 'progress':
          return b.integer('progress').compareTo(a.integer('progress'));
        case 'hours':
          return b.integer('hours').compareTo(a.integer('hours'));
        default:
          return a.str('dueDate').compareTo(b.str('dueDate'));
      }
    }

    items.sort(cmp);
    final pageSize = (int.tryParse(q['pageSize'] ?? '') ?? 20).clamp(1, 100).toInt();
    final page = (int.tryParse(q['page'] ?? '') ?? 1).clamp(1, 1000).toInt();
    final start = (page - 1) * pageSize;
    final slice = start >= items.length ? <DocMap>[] : items.skip(start).take(pageSize).toList();
    return jsonOk({
      'items': [for (final i in slice) initiativeJson(db, i, now)],
      'total': items.length,
      'page': page,
      'pageSize': pageSize,
      'statusCounts': counts,
    });
  }

  Response _initiative(Request request, String id) {
    final p = requireRead(request, Feature.initiatives);
    final i = db.initiatives.byId(id);
    if (i == null || !visibleUnitIds(db, p.user).contains(i.str('unitId'))) {
      throw ApiError.notFound('Iniciativa não encontrada.');
    }
    final now = ctx.clock.now();
    final json = initiativeJson(db, i, now);
    final progress = i.integer('progress');
    final current = progress >= 100 ? 12 : (progress * 12 / 100).floor() + 1;
    final stages = [
      for (final s in ProjectStages.all)
        {
          'number': s.number,
          'name': s.name,
          'owner': s.owner,
          'state': s.number < current ? 'done' : (s.number == current ? 'current' : 'todo'),
        },
    ];
    final deliveries = [
      for (final d in db.deliveries.all)
        if (d.strOrNull('initiativeId') == id && d.str('state') != 'hidden') d,
    ]..sort((a, b) => b.str('createdAt').compareTo(a.str('createdAt')));
    final overlap = db.overlaps.firstWhere(
      (o) => o.strOrNull('aId') == id || o.strOrNull('bId') == id,
    );
    final project = db.projects.firstWhere((x) => x.strOrNull('initiativeId') == id);
    return jsonOk({
      ...json,
      'stages': stages,
      'currentStage': current,
      'projectId': project?.id,
      'deliveriesList': [
        for (final d in deliveries.take(10))
          {
            'id': d.id,
            'text': d.str('title'),
            'commit': d.str('commit'),
            'pr': d['pr'],
            'at': d.str('createdAt'),
            'maintenance': d.flag('maintenance'),
          },
      ],
      'overlap': overlap == null ? null : overlapJson(db, overlap, now),
    });
  }

  // ----------------------------------------------------- sobreposições
  bool _overlapVisible(DocMap o, Set<String> scope) {
    final a = db.initiatives.byId(o.strOrNull('aId'));
    final b = db.initiatives.byId(o.strOrNull('bId'));
    return (a != null && scope.contains(a.str('unitId'))) ||
        (b != null && scope.contains(b.str('unitId')));
  }

  Response _overlaps(Request request) {
    final p = requireRead(request, Feature.overlaps);
    final scope = visibleUnitIds(db, p.user);
    final now = ctx.clock.now();
    final status = request.url.queryParameters['status'];
    final list = [
      for (final o in db.overlaps.all)
        if (_overlapVisible(o, scope) && (status == null || status.isEmpty || o.str('status', 'open') == status))
          overlapJson(db, o, now),
    ]..sort((a, b) => (b['similarity']! as int).compareTo(a['similarity']! as int));
    return jsonOk({'items': list, 'canDecide': Permissions.canWrite(p.role, Feature.overlaps)});
  }

  DocMap _visibleOverlap(Request request, String id) {
    final p = requireRead(request, Feature.overlaps);
    final o = db.overlaps.byId(id);
    if (o == null || !_overlapVisible(o, visibleUnitIds(db, p.user))) {
      throw ApiError.notFound('Sobreposição não encontrada.');
    }
    return o;
  }

  Response _overlap(Request request, String id) {
    final o = _visibleOverlap(request, id);
    final p = principalOf(request);
    return jsonOk({
      ...overlapJson(db, o, ctx.clock.now()),
      'canDecide': Permissions.canWrite(p.role, Feature.overlaps),
    });
  }

  Future<Response> _decide(Request request, String id) async {
    final p = requireWrite(request, Feature.overlaps);
    final o = _visibleOverlap(request, id);
    final body = await readJson(request);
    final decision = OverlapDecision.tryParse(body.optString('decision', max: 20));
    if (decision == null) {
      throw ApiError.unprocessable('Escolha Unificar, Manter as duas ou Pausar uma.', 'invalid_decision');
    }
    String? pausedId;
    if (decision == OverlapDecision.pause) {
      pausedId = body.optString('pausedId', max: 60);
      if (pausedId != o.strOrNull('aId') && pausedId != o.strOrNull('bId')) {
        throw ApiError.unprocessable('Diga qual iniciativa será pausada.', 'missing_pausedId');
      }
    }
    final now = ctx.clock.now();
    o['status'] = 'decided';
    o['decision'] = decision.wire;
    o['decisionNote'] = body.optString('note', max: 500);
    o['decidedBy'] = p.id;
    o['decidedAt'] = isoUtc(now);
    if (pausedId != null) {
      o['pausedId'] = pausedId;
      final init = db.initiatives.byId(pausedId);
      if (init != null) {
        init['status'] = InitiativeStatus.parado.wire;
        await db.initiatives.put(init);
      }
    }
    await db.overlaps.put(o);
    await ctx.gamification.award(p.user, 'decisions', 15);

    final a = db.initiatives.byId(o.strOrNull('aId'));
    final b = db.initiatives.byId(o.strOrNull('bId'));
    await ctx.notifier.send(
      event: 'overlap',
      title: 'Sobreposição decidida: ${decision.label}',
      body: '${a?.str('name') ?? ''} × ${b?.str('name') ?? ''}',
      link: '/painel/sobreposicoes',
      roles: {UserRole.gestao, UserRole.po},
      unitIds: {
        if (a != null) a.str('unitId'),
        if (b != null) b.str('unitId'),
      },
      exceptUserId: p.id,
    );
    return jsonOk(overlapJson(db, o, now));
  }

  Future<Response> _track(Request request, String id) async {
    requireWrite(request, Feature.overlaps);
    final o = _visibleOverlap(request, id);
    o['status'] = 'tracking';
    await db.overlaps.put(o);
    return jsonOk(overlapJson(db, o, ctx.clock.now()));
  }

  // ----------------------------------------------------------- riscos
  Response _risks(Request request) {
    final p = requireRead(request, Feature.risks);
    final scope = _scope(request, p);
    final now = ctx.clock.now();
    final items = riskList(db, scope, now);
    final meta = db.settings.byId('meta') ?? <String, Object?>{};
    final counts = <String, int>{};
    for (final i in items) {
      counts['${i['status']}'] = (counts['${i['status']}'] ?? 0) + 1;
    }
    return jsonOk({
      'items': items,
      'statusCounts': counts,
      'evolution': {
        'open': meta.ints('risksOpen'),
        'resolved': meta.ints('risksResolved'),
      },
      'delayReasons': [
        for (final r in (meta['delayReasons'] as List? ?? const []))
          if (r is List && r.length == 2) {'reason': '${r[0]}', 'count': (r[1] as num).toInt()},
      ],
      'avgDelayDays': meta.number('avgDelayDays'),
    });
  }
}
