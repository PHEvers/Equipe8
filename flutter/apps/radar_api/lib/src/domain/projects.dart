import 'package:radar_core/radar_core.dart';

import '../store/db.dart';
import '../util/clock.dart';
import 'metrics.dart';

String _userName(Db db, String? id) => db.users.byId(id)?.str('name') ?? '';

/// Horas por etapa do projeto (as 12 fixas, ajustadas pelo cadastro).
List<int> stageHoursOf(DocMap p) {
  final h = p.ints('stageHours');
  return h.length == ProjectStages.count ? h : ProjectStages.defaultHours;
}

int progressPct(DocMap p) {
  final status = ProjectStatus.parse(p.strOrNull('status'));
  if (status == ProjectStatus.concluido) return 100;
  if (status == ProjectStatus.fila) return 0;
  return (p.integer('stage') * 100 / ProjectStages.count).round();
}

DocMap projectJson(Db db, DocMap p, DateTime now) {
  final status = ProjectStatus.parse(p.strOrNull('status'));
  final stage = p.integer('stage');
  final unit = db.units.byId(p.strOrNull('unitId'));
  final def = stage >= 1 && stage <= ProjectStages.count ? ProjectStages.all[stage - 1] : null;
  return <String, Object?>{
    'id': p.id,
    'name': p.str('name'),
    'unitId': p.str('unitId'),
    'unitName': unit?.str('name') ?? '',
    'poId': p.str('poId'),
    'poName': _userName(db, p.strOrNull('poId')),
    'requesterId': p.str('requesterId'),
    'requesterName': _userName(db, p.strOrNull('requesterId')),
    'teamIds': p.strings('teamIds'),
    'stage': stage,
    'stageName': def?.name ?? '',
    'stageOwner': def?.owner ?? '',
    'stageCount': ProjectStages.count,
    'progressPct': progressPct(p),
    'status': status.wire,
    'statusLabel': status.label,
    'origDueDate': p.str('origDueDate'),
    'dueDate': p.str('dueDate'),
    'daysToDue': daysUntil(p.strOrNull('dueDate'), now),
    'hoursSpent': p.integer('hoursSpent'),
    'hoursEstimated': p.integer('hoursEstimated'),
    'goalId': p.strOrNull('goalId'),
    'goalName': p.strOrNull('goalId') == null ? null : db.goals.byId(p.strOrNull('goalId'))?.str('name'),
    'expectedGain': p.str('expectedGain'),
    'initiativeId': p.strOrNull('initiativeId'),
    'startDate': p.str('startDate'),
  };
}

DocMap stageJson(StageSchedule s, int current, DocMap p) {
  final def = ProjectStages.all[s.number - 1];
  final status = ProjectStatus.parse(p.strOrNull('status'));
  final done = status == ProjectStatus.concluido || s.number < current;
  return <String, Object?>{
    'number': s.number,
    'name': def.name,
    'owner': def.owner,
    'hours': s.hours,
    'start': dateOnly(s.start),
    'end': dateOnly(s.end),
    'state': done ? 'done' : (s.number == current && status != ProjectStatus.fila ? 'current' : 'todo'),
  };
}

/// Etapas com datas calculadas pela capacidade da equipe.
List<DocMap> stagesJson(DocMap p) {
  final start = parseIso(p.strOrNull('startDate')) ?? DateTime.now();
  final plan = ProjectScheduler.plan(
    start: DateTime(start.year, start.month, start.day),
    hours: stageHoursOf(p),
    devs: _devCount(p),
  );
  return [for (final s in plan) stageJson(s, p.integer('stage'), p)];
}

int _devCount(DocMap p) {
  final n = p.strings('teamIds').length;
  return n < 1 ? 1 : n;
}

/// Prefixo das chaves de tarefa (REC-41): três letras do nome do projeto.
String taskPrefix(Db db, DocMap project) {
  for (final t in db.tasks.all) {
    if (t.strOrNull('projectId') == project.id) {
      final key = t.str('key');
      final dash = key.indexOf('-');
      if (dash > 0) return key.substring(0, dash);
    }
  }
  const from = 'ÁÀÂÃÄÉÈÊËÍÌÎÏÓÒÔÕÖÚÙÛÜÇ';
  const to = 'AAAAAEEEEIIIIOOOOOUUUUC';
  final buffer = StringBuffer();
  for (final ch in project.str('name').toUpperCase().split('')) {
    final i = from.indexOf(ch);
    final c = i >= 0 ? to[i] : ch;
    if (RegExp(r'[A-Z]').hasMatch(c)) buffer.write(c);
    if (buffer.length >= 3) break;
  }
  final prefix = buffer.toString();
  return prefix.length < 2 ? 'PRJ' : prefix;
}

String nextTaskKey(Db db, DocMap project) {
  final prefix = taskPrefix(db, project);
  var max = 0;
  for (final t in db.tasks.all) {
    final key = t.str('key');
    if (key.startsWith('$prefix-')) {
      final n = int.tryParse(key.substring(prefix.length + 1)) ?? 0;
      if (n > max) max = n;
    }
  }
  return '$prefix-${max + 1}';
}

DocMap taskJson(Db db, DocMap t) => <String, Object?>{
      'id': t.id,
      'key': t.str('key'),
      'projectId': t.str('projectId'),
      'title': t.str('title'),
      'description': t.str('description'),
      'hours': t.integer('hours'),
      'assigneeId': t.strOrNull('assigneeId'),
      'assigneeName': _userName(db, t.strOrNull('assigneeId')),
      'status': TaskStatus.parse(t.strOrNull('status')).wire,
      'sprint': t.integer('sprint'),
      'pr': t['pr'],
      'doneAt': t.strOrNull('doneAt'),
    };

/// Início da sprint atual: segunda-feira de até 4 dias atrás (sprints de 2
/// semanas). Usado só para o gráfico de burndown.
DateTime sprintStart(DateTime now) {
  var d = dayStart(now).subtract(const Duration(days: 4));
  while (d.weekday != DateTime.monday) {
    d = d.subtract(const Duration(days: 1));
  }
  return d;
}
