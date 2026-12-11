import 'package:radar_core/radar_core.dart';

import '../store/db.dart';
import '../util/clock.dart';

String dateOnly(DateTime d) => isoUtc(dayStart(d)).substring(0, 10);

int daysUntil(String? isoDate, DateTime now) {
  final d = parseIso(isoDate);
  if (d == null) return 0;
  return dayStart(d).difference(dayStart(now)).inDays;
}

double _round1(num v) => (v * 10).round() / 10;

int _pct(num part, num total) => total == 0 ? 0 : (part * 100 / total).round();

double? _delta(num now, num before) => before == 0 ? null : _round1((now - before) * 100 / before);

String _goalName(Db db, String? id) => db.goals.byId(id)?.str('name') ?? 'Sem objetivo definido';

/// Iniciativa como o app a recebe.
DocMap initiativeJson(Db db, DocMap i, DateTime now) {
  final unit = db.units.byId(i.strOrNull('unitId'));
  final status = InitiativeStatus.parse(i.strOrNull('status'));
  final goalId = i.strOrNull('goalId');
  return <String, Object?>{
    'id': i.id,
    'name': i.str('name'),
    'unitId': i.str('unitId'),
    'unitName': unit?.str('name') ?? '',
    'tool': unit?.str('tool') ?? 'github',
    'goalId': goalId,
    'goalName': goalId == null ? null : _goalName(db, goalId),
    'goalColor': goalId == null ? null : db.goals.byId(goalId)?.str('color'),
    'status': status.wire,
    'statusLabel': status.label,
    'progress': i.integer('progress'),
    'deliveries': i.integer('deliveries'),
    'hours': i.integer('hours'),
    'dueDate': i.str('dueDate'),
    'daysToDue': daysUntil(i.strOrNull('dueDate'), now),
    'team': i.str('team'),
    'lastDeliveryAt': i.strOrNull('lastDeliveryAt'),
    'risk': i['risk'],
    'scope': i.strings('scope'),
    'overlapId': _overlapOf(db, i.id)?.id,
  };
}

DocMap? _overlapOf(Db db, String initiativeId) => db.overlaps.firstWhere(
      (o) => o.strOrNull('aId') == initiativeId || o.strOrNull('bId') == initiativeId,
    );

List<DocMap> initiativesIn(Db db, Set<String> unitIds) =>
    db.initiatives.where((i) => unitIds.contains(i.str('unitId')));

DocMap overlapJson(Db db, DocMap o, DateTime now) {
  final a = db.initiatives.byId(o.strOrNull('aId'));
  final b = db.initiatives.byId(o.strOrNull('bId'));
  DocMap side(DocMap? i) => <String, Object?>{
        'id': i?.id,
        'name': i?.str('name') ?? '',
        'unitId': i?.str('unitId') ?? '',
        'unitName': db.units.byId(i?.strOrNull('unitId'))?.str('name') ?? '',
        'hours': i?.integer('hours') ?? 0,
        'progress': i?.integer('progress') ?? 0,
        'scope': i?.strings('scope') ?? <String>[],
        'team': i?.str('team') ?? '',
      };
  final hours = (a?.integer('hours') ?? 0) + (b?.integer('hours') ?? 0);
  final decision = o.strOrNull('decision');
  return <String, Object?>{
    'id': o.id,
    'a': side(a),
    'b': side(b),
    'similarity': o.integer('similarity'),
    'shared': o.integer('shared'),
    'total': o.integer('total'),
    'status': o.str('status', 'open'),
    'decision': decision,
    'decisionLabel': OverlapDecision.tryParse(decision)?.label,
    'decidedBy': o.strOrNull('decidedBy'),
    'decidedAt': o.strOrNull('decidedAt'),
    'savingsHours': o.integer('savingsHours'),
    'sharedText': o.str('sharedText').replaceAll('{hours}', '$hours'),
    'explanation': o.str('explanation'),
    'leader': o.str('leader'),
    'createdAt': o.str('createdAt'),
  };
}

const Map<String, int> _riskOrder = {'atrasado': 0, 'parado': 1, 'em_risco': 2};

List<DocMap> riskList(Db db, Set<String> unitIds, DateTime now) {
  final items = [
    for (final i in initiativesIn(db, unitIds))
      if (InitiativeStatus.parse(i.strOrNull('status')).isRisk) i,
  ];
  items.sort((a, b) {
    final c = (_riskOrder[a.str('status')] ?? 9).compareTo(_riskOrder[b.str('status')] ?? 9);
    if (c != 0) return c;
    return a.str('dueDate').compareTo(b.str('dueDate'));
  });
  return [for (final i in items) initiativeJson(db, i, now)];
}

String _riskLine(DocMap init) {
  final risk = init['risk'];
  if (risk is Map && risk['cause'] is String) return risk['cause']! as String;
  return '';
}

/// Painel de diretoria / gestão / unidade. [unitIds] é o recorte.
DocMap dashboardJson(Db db, Set<String> unitIds, DateTime now, {required bool allUnits}) {
  final units = [for (final u in db.units.all) if (unitIds.contains(u.id)) u];
  final inits = initiativesIn(db, unitIds);
  final meta = db.settings.byId('meta') ?? <String, Object?>{};
  final allInitCount = db.initiatives.length;
  final factor = allInitCount == 0 ? 0.0 : inits.length / allInitCount;

  int weekTotal(DocMap u) => u.ints('weekly').fold(0, (a, b) => a + b);
  final deliveries = units.fold<int>(0, (a, u) => a + weekTotal(u));
  final prevDeliveries = units.fold<int>(0, (a, u) => a + u.integer('prevDeliveries'));

  final withGoal = inits.where((i) => i.strOrNull('goalId') != null).length;
  final atRisk = inits.where((i) => InitiativeStatus.parse(i.strOrNull('status')).isRisk).length;
  final alignment = _pct(withGoal, inits.length);
  final onTime = _pct(inits.length - atRisk, inits.length);
  final hours = inits.fold<int>(0, (a, i) => a + i.integer('hours'));
  final openOverlaps = [
    for (final o in db.overlaps.all)
      if (o.str('status', 'open') != 'decided' &&
          (_inScope(db, o.strOrNull('aId'), unitIds) || _inScope(db, o.strOrNull('bId'), unitIds)))
        o,
  ];

  // Série semanal (10 semanas até hoje + 3 de projeção).
  final weekly = List<int>.filled(10, 0);
  for (final u in units) {
    final w = u.ints('weekly');
    for (var k = 0; k < 10 && k < w.length; k++) {
      weekly[k] += w[k];
    }
  }
  final realized = <int>[];
  var run = 0;
  for (final w in weekly) {
    run += w;
    realized.add(run);
  }
  final recent = weekly.sublist(7);
  final rate = recent.fold<int>(0, (a, b) => a + b) / recent.length;
  final projection = <int>[];
  var proj = run.toDouble();
  for (var k = 0; k < 3; k++) {
    proj += rate;
    projection.add(proj.round());
  }
  final plan = (((meta.integer('quarterPlan', 200)) * factor)).round();
  final totalPrev = db.units.all.fold<int>(0, (a, u) => a + u.integer('prevDeliveries'));
  final prevShare = totalPrev == 0 ? 0.0 : prevDeliveries / totalPrev;
  final prevWeekly = meta.ints('prevQuarterWeekly');
  final prevCum = <int>[];
  var pr = 0.0;
  for (final v in prevWeekly) {
    pr += v * prevShare;
    prevCum.add(pr.round());
  }
  final start = dayStart(now).subtract(const Duration(days: 70));
  final weekStarts = [for (var k = 0; k < 13; k++) dateOnly(start.add(Duration(days: 7 * k)))];
  final projected = projection.isEmpty ? run : projection.last;
  final delayedPlanned = atRisk;

  // Esforço por objetivo.
  final effort = <DocMap>[];
  for (final g in db.goals.all) {
    final gi = inits.where((i) => i.strOrNull('goalId') == g.id).toList();
    final h = gi.fold<int>(0, (a, i) => a + i.integer('hours'));
    effort.add({
      'goalId': g.id,
      'name': g.str('name'),
      'color': g.str('color'),
      'hours': h,
      'initiatives': gi.length,
      'deliveries': gi.fold<int>(0, (a, i) => a + i.integer('deliveries')),
      'pct': _pct(h, hours),
    });
  }
  final none = inits.where((i) => i.strOrNull('goalId') == null).toList();
  final noneHours = none.fold<int>(0, (a, i) => a + i.integer('hours'));
  final noGoal = <String, Object?>{
    'hours': noneHours,
    'initiatives': none.length,
    'deliveries': none.fold<int>(0, (a, i) => a + i.integer('deliveries')),
    'pct': _pct(noneHours, hours),
  };

  // Tabela de unidades.
  final rows = <DocMap>[];
  for (final u in units) {
    final ui = inits.where((i) => i.str('unitId') == u.id).toList();
    final risk = ui.where((i) => InitiativeStatus.parse(i.strOrNull('status')).isRisk).length;
    final aligned = ui.where((i) => i.strOrNull('goalId') != null).length;
    final d = weekTotal(u);
    rows.add({
      'unitId': u.id,
      'name': u.str('name'),
      'tool': u.str('tool'),
      'address': u.str('address'),
      'deliveries': d,
      'vsPrevPct': _delta(d, u.integer('prevDeliveries')),
      'initiatives': ui.length,
      'alignmentPct': _pct(aligned, ui.length),
      'onTimePct': _pct(ui.length - risk, ui.length),
      'atRisk': risk,
      'syncedAt': u.str('syncedAt'),
      'cycleDays': u.number('cycleDays'),
    });
  }
  rows.sort((a, b) => (b['deliveries']! as int).compareTo(a['deliveries']! as int));

  // Riscos, sobreposições e feed.
  final risks = riskList(db, unitIds, now);
  final overlaps = [for (final o in openOverlaps) overlapJson(db, o, now)];
  overlaps.sort((a, b) => (b['similarity']! as int).compareTo(a['similarity']! as int));
  final feedDocs = [
    for (final d in db.deliveries.all)
      if (d.str('state') == 'published' &&
          unitIds.contains(db.initiatives.byId(d.strOrNull('initiativeId'))?.str('unitId')))
        d,
  ]..sort((a, b) => b.str('createdAt').compareTo(a.str('createdAt')));
  final feed = [
    for (final d in feedDocs.take(6))
      () {
        final init = db.initiatives.byId(d.strOrNull('initiativeId'));
        final unit = db.units.byId(init?.strOrNull('unitId'));
        return <String, Object?>{
          'id': d.id,
          'unitName': unit?.str('name') ?? '',
          'tool': unit?.str('tool') ?? 'github',
          'text': d.str('title'),
          'at': d.str('createdAt'),
        };
      }(),
  ];

  final cancelled = ((meta.integer('cancelled')) * factor).round();
  final duplicated = ((meta.integer('duplicated')) * factor).round();
  final inProgress = (plan - cancelled - duplicated - deliveries).clamp(0, plan).toInt();

  return <String, Object?>{
    'allUnits': allUnits,
    'unitCount': units.length,
    'initiativeCount': inits.length,
    'updatedAt': isoUtc(now),
    'kpis': <String, Object?>{
      'deliveries': deliveries,
      'deliveriesDeltaPct': _delta(deliveries, prevDeliveries),
      'alignmentPct': alignment,
      'alignmentDelta': allUnits ? alignment - meta.integer('prevAlignmentPct') : null,
      'onTimePct': onTime,
      'onTimeDelta': allUnits ? onTime - meta.integer('prevOnTimePct') : null,
      'atRisk': atRisk,
      'atRiskDelta': allUnits ? atRisk - meta.integer('prevRiskCount') : null,
      'overlaps': openOverlaps.where((o) => o.str('status', 'open') == 'open').length,
      'hours': hours,
      'hoursDeltaPct': allUnits ? _delta(hours, meta.integer('prevHours')) : null,
    },
    'projection': <String, Object?>{
      'realized': run,
      'projected': projected,
      'plan': plan,
      'plannedPct': _pct(projected, plan),
      'vsPrevPct': _delta(projected, prevCum.isEmpty ? 0 : prevCum.last),
      'prevFinal': prevCum.isEmpty ? 0 : prevCum.last,
      'delayedInitiatives': delayedPlanned,
      'weekStarts': weekStarts,
      'realizedCum': realized,
      'projectionCum': projection,
      'prevCum': prevCum,
    },
    'effort': effort,
    'effortNoGoal': noGoal,
    'units': rows,
    'overlaps': overlaps,
    'risks': [
      for (final r in risks.take(6))
        {...r, 'line': _riskLine(r)},
    ],
    'feed': feed,
    'waterfall': <String, Object?>{
      'planned': plan,
      'cancelled': cancelled,
      'duplicated': duplicated,
      'inProgress': inProgress,
      'delivered': deliveries,
    },
    'delayReasons': [
      for (final r in (meta['delayReasons'] as List? ?? const []))
        if (r is List && r.length == 2) {'reason': '${r[0]}', 'count': (r[1] as num).toInt()},
    ],
    'avgDelayDays': meta.number('avgDelayDays'),
  };
}

bool _inScope(Db db, String? initiativeId, Set<String> unitIds) {
  final i = db.initiatives.byId(initiativeId);
  return i != null && unitIds.contains(i.str('unitId'));
}
