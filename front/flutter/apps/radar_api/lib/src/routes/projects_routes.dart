import 'package:radar_core/radar_core.dart';
import 'package:shelf/shelf.dart';
import 'package:shelf_router/shelf_router.dart';

import '../auth/guard.dart';
import '../context.dart';
import '../domain/metrics.dart';
import '../domain/projects.dart';
import '../auth/auth_service.dart' show Principal;
import '../domain/users.dart';
import '../store/db.dart';
import '../util/clock.dart';
import '../util/http.dart';
import '../util/ids.dart';

const List<String> _tabs = ['andamento', 'aguardando', 'concluidos', 'fila'];

/// Projetos, etapas, aceites, prioridade, backlog, tarefas e visão do PO.
class ProjectsRoutes {
  ProjectsRoutes(this.ctx);

  final ApiContext ctx;

  Db get db => ctx.db;

  Router get router {
    final r = Router();
    r.get('/projects', _list);
    r.post('/projects', _create);
    r.post('/projects/preview-schedule', _preview);
    r.get('/projects/<id>', _detail);
    r.post('/projects/<id>/request-acceptance', _requestAcceptance);
    r.post('/projects/<id>/approve', _approve);
    r.get('/projects/<id>/tasks', _tasks);
    r.post('/projects/<id>/tasks', _createTask);
    r.patch('/tasks/<id>', _updateTask);
    r.get('/po/overview', _poOverview);
    r.post('/acceptances/<id>/accept', _accept);
    r.post('/acceptances/<id>/return', _return);
    r.post('/backlog', _createBacklog);
    r.post('/backlog/<id>/to-sprint', _toSprint);
    r.get('/priority-requests', _requests);
    r.post('/priority-requests', _createRequest);
    r.post('/priority-requests/<id>/decide', _decideRequest);
    r.post('/changes', _createChange);
    r.post('/changes/<id>/status', _changeStatus);
    return r;
  }

  // ------------------------------------------------------------ acesso
  Principal _reader(Request request) {
    final p = principalOf(request);
    if (!Permissions.canRead(p.role, Feature.projectRegistry) &&
        !Permissions.canRead(p.role, Feature.projectTasks)) {
      throw ApiError.forbidden();
    }
    return p;
  }

  bool _canSee(Principal p, DocMap project) {
    if (Permissions.seesAllUnits(p.role)) return true;
    if (p.role == UserRole.desenvolvedor) {
      return project.strings('teamIds').contains(p.id);
    }
    if (p.role == UserRole.po && project.str('poId') == p.id) return true;
    return visibleUnitIds(db, p.user).contains(project.str('unitId'));
  }

  DocMap _project(Request request, String id) {
    final p = _reader(request);
    final project = db.projects.byId(id);
    if (project == null || !_canSee(p, project)) throw ApiError.notFound('Projeto não encontrado.');
    return project;
  }

  // ------------------------------------------------------------- lista
  static String _tabOf(DocMap p) {
    switch (ProjectStatus.parse(p.strOrNull('status'))) {
      case ProjectStatus.aguardandoAprovacao:
        return 'aguardando';
      case ProjectStatus.concluido:
        return 'concluidos';
      case ProjectStatus.fila:
        return 'fila';
      default:
        return 'andamento';
    }
  }

  Response _list(Request request) {
    final p = _reader(request);
    final q = request.url.queryParameters;
    final now = ctx.clock.now();
    var items = [for (final x in db.projects.all) if (_canSee(p, x)) x];
    final unitsParam = q['units'];
    if (unitsParam != null && unitsParam.isNotEmpty) {
      final wanted = unitsParam.split(',').toSet();
      items = items.where((x) => wanted.contains(x.str('unitId'))).toList();
    }
    if (q['mine'] == 'true') {
      items = items.where((x) => x.str('poId') == p.id).toList();
    }
    final counts = {for (final t in _tabs) t: items.where((x) => _tabOf(x) == t).length};
    final tab = _tabs.contains(q['tab']) ? q['tab']! : 'andamento';
    final shown = items.where((x) => _tabOf(x) == tab).toList()
      ..sort((a, b) => a.str('dueDate').compareTo(b.str('dueDate')));

    final active = items.where((x) => _tabOf(x) == 'andamento').toList();
    int count(ProjectStatus s) => active.where((x) => x.str('status') == s.wire).length;
    final spent = active.fold<int>(0, (a, x) => a + x.integer('hoursSpent'));
    final estimated = active.fold<int>(0, (a, x) => a + x.integer('hoursEstimated'));
    final byStage = [
      for (final s in ProjectStages.all)
        {
          'number': s.number,
          'name': s.name,
          'count': active.where((x) => x.integer('stage') == s.number).length,
        },
    ];
    final open = db.priorityRequests.where((r) => r.str('status', 'open') == 'open');
    return jsonOk({
      'items': [for (final x in shown) projectJson(db, x, now)],
      'counts': counts,
      'kpis': {
        'active': active.length,
        'noPrazo': count(ProjectStatus.noPrazo),
        'emRisco': count(ProjectStatus.emRisco),
        'atrasados': count(ProjectStatus.atrasado),
        'hoursSpent': spent,
        'hoursEstimated': estimated,
        'hoursPct': estimated == 0 ? 0 : (spent * 100 / estimated).round(),
      },
      'byStage': byStage,
      'pendingRequests': Permissions.canWrite(p.role, Feature.priorityRequests)
          ? [for (final r in open) _requestJson(r, now)]
          : <Object>[],
      'canCreate': Permissions.canWrite(p.role, Feature.projectRegistry),
    });
  }

  // ----------------------------------------------------- criar projeto
  List<int> _hoursFromBody(Map<String, Object?> body) {
    final raw = body['stageHours'];
    if (raw == null) return ProjectStages.defaultHours;
    if (raw is! List || raw.length != ProjectStages.count) {
      throw ApiError.unprocessable('Informe as horas das 12 etapas.', 'invalid_stage_hours');
    }
    final out = <int>[];
    for (final v in raw) {
      if (v is! num || v < 0 || v > 5000) {
        throw ApiError.unprocessable('Horas inválidas nas etapas.', 'invalid_stage_hours');
      }
      out.add(v.toInt());
    }
    return out;
  }

  DateTime _start(Map<String, Object?> body, DateTime now) {
    final s = body.optString('startDate', max: 10);
    final d = s == null ? null : DateTime.tryParse(s);
    final base = d ?? now;
    return DateTime(base.year, base.month, base.day);
  }

  /// Prévia das datas no passo "Etapas e prazos" do assistente.
  Future<Response> _preview(Request request) async {
    requireWrite(request, Feature.projectRegistry);
    final body = await readJson(request);
    final hours = _hoursFromBody(body);
    final devs = (body.optInt('devs') ?? 1).clamp(1, 50).toInt();
    final plan = ProjectScheduler.plan(
      start: _start(body, ctx.clock.now()),
      hours: hours,
      devs: devs,
    );
    return jsonOk({
      'stages': [
        for (final s in plan)
          {
            'number': s.number,
            'name': ProjectStages.all[s.number - 1].name,
            'owner': ProjectStages.all[s.number - 1].owner,
            'hours': s.hours,
            'start': dateOnly(s.start),
            'end': dateOnly(s.end),
          },
      ],
      'totalHours': ProjectStages.totalHours(hours),
      'deliveryDate': dateOnly(ProjectScheduler.deliveryDate(plan)),
    });
  }

  Future<Response> _create(Request request) async {
    final p = requireWrite(request, Feature.projectRegistry);
    final body = await readJson(request);
    final name = body.reqString('name', max: 120);
    final unitId = body.reqString('unitId', max: 60);
    if (db.units.byId(unitId) == null) throw ApiError.unprocessable('Unidade inválida.', 'invalid_unit');
    if (!visibleUnitIds(db, p.user).contains(unitId)) throw ApiError.forbidden();
    final poId = body.optString('poId', max: 60) ?? (p.role == UserRole.po ? p.id : null);
    if (poId == null || db.users.byId(poId) == null) {
      throw ApiError.unprocessable('Escolha o PO responsável.', 'invalid_po');
    }
    final requesterId = body.optString('requesterId', max: 60) ?? p.id;
    final team = body.stringList('teamIds');
    for (final id in team) {
      if (db.users.byId(id) == null) throw ApiError.unprocessable('Pessoa da equipe inválida.', 'invalid_team');
    }
    final goalId = body.optString('goalId', max: 60);
    if (goalId != null && db.goals.byId(goalId) == null) {
      throw ApiError.unprocessable('Objetivo inválido.', 'invalid_goal');
    }
    final hours = _hoursFromBody(body);
    final now = ctx.clock.now();
    final start = _start(body, now);
    final plan = ProjectScheduler.plan(start: start, hours: hours, devs: team.isEmpty ? 1 : team.length);
    final due = dateOnly(ProjectScheduler.deliveryDate(plan));
    final draft = body.optBool('draft') ?? false;

    final project = <String, Object?>{
      'id': newId('p_'),
      'name': name,
      'unitId': unitId,
      'poId': poId,
      'requesterId': requesterId,
      'teamIds': team,
      'stage': draft ? 0 : 1,
      'status': draft ? ProjectStatus.fila.wire : ProjectStatus.noPrazo.wire,
      'origDueDate': due,
      'dueDate': due,
      'startDate': dateOnly(start),
      'createdAt': isoUtc(now),
      'hoursSpent': 0,
      'hoursEstimated': ProjectStages.totalHours(hours),
      'stageHours': hours,
      'goalId': goalId,
      'expectedGain': body.optString('expectedGain', max: 200) ?? '',
      'initiativeId': null,
      'connector': body['connector'] is Map
          ? {
              'tool': SourceTool.parse((body['connector']! as Map)['tool'] as String?).wire,
              'address': '${(body['connector']! as Map)['address'] ?? ''}',
            }
          : null,
    };
    await db.projects.put(project);
    await ctx.notifier.send(
      event: 'priority',
      title: 'Novo projeto: $name',
      body: '${db.units.byId(unitId)?.str('name') ?? ''} · entrega prevista em ${project.str('dueDate')}',
      link: '/projetos/${project.id}',
      roles: {UserRole.diretoria, UserRole.gestao},
      unitIds: {unitId},
      exceptUserId: p.id,
    );
    return jsonOk(projectJson(db, project, now), status: 201);
  }

  // ----------------------------------------------------------- detalhe
  Response _detail(Request request, String id) {
    final project = _project(request, id);
    final p = principalOf(request);
    final now = ctx.clock.now();
    final pending = db.acceptances
        .where((a) => a.str('projectId') == id && a.str('status', 'pending') == 'pending');
    return jsonOk({
      ...projectJson(db, project, now),
      'stages': stagesJson(project),
      'team': [
        for (final uid in project.strings('teamIds'))
          if (db.users.byId(uid) != null)
            {
              'id': uid,
              'name': db.users.byId(uid)!.str('name'),
              'initials': initialsOf(db.users.byId(uid)!.str('name')),
            },
      ],
      'pendingAcceptances': [for (final a in pending) _acceptanceJson(a)],
      'changes': [
        for (final c in db.changes.all)
          if (c.str('projectId') == id) _changeJson(c),
      ],
      'backlog': [
        for (final b in db.backlog.all)
          if (b.str('projectId') == id) _backlogJson(b),
      ],
      'connector': project['connector'],
      'canAccept': Permissions.canWrite(p.role, Feature.projectAcceptance) && project.str('poId') == p.id,
      'canApprove': p.role == UserRole.diretoria,
    });
  }

  Map<String, Object?> _acceptanceJson(DocMap a) {
    final project = db.projects.byId(a.strOrNull('projectId'));
    final stage = a.integer('stage');
    return {
      'id': a.id,
      'projectId': a.str('projectId'),
      'projectName': project?.str('name') ?? '',
      'stage': stage,
      'stageName': stage >= 1 && stage <= ProjectStages.count ? ProjectStages.all[stage - 1].name : '',
      'text': a.str('text'),
      'status': a.str('status', 'pending'),
      'createdAt': a.str('createdAt'),
    };
  }

  Map<String, Object?> _changeJson(DocMap c) => {
        'id': c.id,
        'projectId': c.str('projectId'),
        'kind': c.str('kind'),
        'title': c.str('title'),
        'when': c.str('when'),
        'status': c.str('status'),
        'createdAt': c.str('createdAt'),
      };

  Map<String, Object?> _backlogJson(DocMap b) => {
        'id': b.id,
        'title': b.str('title'),
        'projectId': b.str('projectId'),
        'projectName': db.projects.byId(b.strOrNull('projectId'))?.str('name') ?? '',
        'origin': b.str('origin'),
        'value': b.str('value'),
        'urgency': b.str('urgency'),
        'effort': b.integer('effort'),
      };

  // ----------------------------------------------------- aceite/etapas
  Future<Response> _requestAcceptance(Request request, String id) async {
    final project = _project(request, id);
    final p = principalOf(request);
    final isTeam = project.strings('teamIds').contains(p.id);
    if (!(project.str('poId') == p.id || isTeam || p.role == UserRole.diretoria)) throw ApiError.forbidden();
    final status = ProjectStatus.parse(project.strOrNull('status'));
    if (status == ProjectStatus.concluido || status == ProjectStatus.fila) {
      throw ApiError.unprocessable('Este projeto não está em andamento.', 'not_active');
    }
    final stage = project.integer('stage');
    final existing = db.acceptances.firstWhere((a) =>
        a.str('projectId') == id && a.integer('stage') == stage && a.str('status', 'pending') == 'pending');
    if (existing != null) throw ApiError(409, 'already_pending', 'Já existe um aceite pendente para esta etapa.');
    final body = await readJson(request);
    final acceptance = <String, Object?>{
      'id': newId('a_'),
      'projectId': id,
      'stage': stage,
      'text': body.optString('text', max: 300) ?? 'Etapa ${ProjectStages.all[stage - 1].name} concluída pela equipe.',
      'status': 'pending',
      'createdAt': isoUtc(ctx.clock.now()),
    };
    await db.acceptances.put(acceptance);
    await ctx.notifier.send(
      event: 'priority',
      title: 'Aceite pendente: ${project.str('name')}',
      body: 'Etapa $stage · ${ProjectStages.all[stage - 1].name}',
      link: '/projetos/meus',
      userIds: [project.str('poId')],
      decision: true,
      exceptUserId: p.id,
    );
    return jsonOk(_acceptanceJson(acceptance), status: 201);
  }

  /// Avança a etapa: se a próxima for a aprovação final, espera a diretoria.
  Future<void> _advance(DocMap project) async {
    final next = project.integer('stage') + 1;
    if (next > ProjectStages.count) {
      project['status'] = ProjectStatus.concluido.wire;
      project['stage'] = ProjectStages.count;
    } else {
      project['stage'] = next;
      if (next == 10) {
        project['status'] = ProjectStatus.aguardandoAprovacao.wire;
      } else if (ProjectStatus.parse(project.strOrNull('status')) == ProjectStatus.aguardandoAprovacao) {
        project['status'] = ProjectStatus.noPrazo.wire;
      }
    }
    await db.projects.put(project);
  }

  DocMap _pendingAcceptance(Request request, String id) {
    final p = requireWrite(request, Feature.projectAcceptance);
    final a = db.acceptances.byId(id);
    final project = db.projects.byId(a?.strOrNull('projectId'));
    if (a == null || project == null || a.str('status', 'pending') != 'pending') {
      throw ApiError.notFound('Aceite não encontrado.');
    }
    if (project.str('poId') != p.id) throw ApiError.forbidden('Só o PO do projeto aceita a etapa.');
    return a;
  }

  Future<Response> _accept(Request request, String id) async {
    final a = _pendingAcceptance(request, id);
    final p = principalOf(request);
    final project = db.projects.byId(a.str('projectId'))!;
    a['status'] = 'accepted';
    a['decidedAt'] = isoUtc(ctx.clock.now());
    await db.acceptances.put(a);
    if (project.integer('stage') == a.integer('stage')) await _advance(project);
    await ctx.gamification.award(p.user, 'stages', 20);
    return jsonOk(projectJson(db, project, ctx.clock.now()));
  }

  Future<Response> _return(Request request, String id) async {
    final a = _pendingAcceptance(request, id);
    final body = await readJson(request);
    final project = db.projects.byId(a.str('projectId'))!;
    a['status'] = 'returned';
    a['note'] = body.optString('note', max: 300);
    a['decidedAt'] = isoUtc(ctx.clock.now());
    await db.acceptances.put(a);
    await ctx.notifier.send(
      event: 'risk',
      title: 'Etapa devolvida: ${project.str('name')}',
      body: a.str('note').isEmpty ? 'O PO pediu ajustes na etapa ${a.integer('stage')}.' : a.str('note'),
      link: '/projetos/${project.id}',
      userIds: project.strings('teamIds'),
    );
    return jsonOk({'ok': true});
  }

  /// Aprovação final da diretoria (projetos "Aguardando aprovação").
  Future<Response> _approve(Request request, String id) async {
    final project = _project(request, id);
    final p = principalOf(request);
    if (p.role != UserRole.diretoria) throw ApiError.forbidden('Só a diretoria aprova.');
    if (project.str('status') != ProjectStatus.aguardandoAprovacao.wire) {
      throw ApiError.unprocessable('Este projeto não está aguardando aprovação.', 'not_waiting');
    }
    final body = await readJson(request);
    final approve = body.optBool('approve') ?? true;
    if (approve) {
      project['status'] = ProjectStatus.noPrazo.wire;
      project['stage'] = project.integer('stage') + 1 > ProjectStages.count
          ? ProjectStages.count
          : project.integer('stage') + 1;
    } else {
      project['status'] = ProjectStatus.emRisco.wire;
      project['stage'] = (project.integer('stage') - 1).clamp(1, ProjectStages.count).toInt();
    }
    await db.projects.put(project);
    await ctx.gamification.award(p.user, 'decisions', 15);
    await ctx.notifier.send(
      event: 'priority',
      title: approve ? 'Projeto aprovado: ${project.str('name')}' : 'Projeto devolvido: ${project.str('name')}',
      body: body.optString('note', max: 300) ?? '',
      link: '/projetos/${project.id}',
      userIds: [project.str('poId'), ...project.strings('teamIds')],
      exceptUserId: p.id,
    );
    return jsonOk(projectJson(db, project, ctx.clock.now()));
  }

  // ----------------------------------------------------------- tarefas
  Response _tasks(Request request, String id) {
    final project = _project(request, id);
    final now = ctx.clock.now();
    final tasks = [for (final t in db.tasks.all) if (t.str('projectId') == id) t];
    final columns = [
      for (final s in TaskStatus.values)
        {
          'status': s.wire,
          'label': s.label,
          'hours': tasks.where((t) => t.str('status') == s.wire).fold<int>(0, (a, t) => a + t.integer('hours')),
          'items': [for (final t in tasks.where((t) => t.str('status') == s.wire)) taskJson(db, t)],
        },
    ];
    final total = tasks.fold<int>(0, (a, t) => a + t.integer('hours'));
    final start = sprintStart(now);
    final today = dayStart(now);
    final points = <Map<String, Object?>>[];
    var businessDays = 0;
    for (var d = start; businessDays < 10; d = d.add(const Duration(days: 1))) {
      if (!BusinessDays.isBusinessDay(d)) continue;
      businessDays++;
      final doneBy = tasks
          .where((t) {
            final at = parseIso(t.strOrNull('doneAt'));
            return t.str('status') == 'done' && at != null && !dayStart(at).isAfter(d);
          })
          .fold<int>(0, (a, t) => a + t.integer('hours'));
      points.add({
        'date': dateOnly(d),
        'ideal': (total * (10 - businessDays) / 9).clamp(0, total).round(),
        'remaining': d.isAfter(today) ? null : total - doneBy,
      });
    }
    final sprint = tasks.fold<int>(0, (a, t) => t.integer('sprint') > a ? t.integer('sprint') : a);
    return jsonOk({
      'project': projectJson(db, project, now),
      'sprint': sprint == 0 ? 1 : sprint,
      'sprintStart': dateOnly(start),
      'totalHours': total,
      'doneHours': tasks.where((t) => t.str('status') == 'done').fold<int>(0, (a, t) => a + t.integer('hours')),
      'columns': columns,
      'burndown': points,
      'team': [
        for (final uid in project.strings('teamIds'))
          if (db.users.byId(uid) != null) {'id': uid, 'name': db.users.byId(uid)!.str('name')},
      ],
    });
  }

  Future<Response> _createTask(Request request, String id) async {
    final project = _project(request, id);
    requireWrite(request, Feature.projectTasks);
    final body = await readJson(request);
    final assignee = body.optString('assigneeId', max: 60);
    if (assignee != null && db.users.byId(assignee) == null) {
      throw ApiError.unprocessable('Pessoa inválida.', 'invalid_assignee');
    }
    final key = nextTaskKey(db, project);
    final task = <String, Object?>{
      'id': 't_$key',
      'key': key,
      'projectId': id,
      'title': body.reqString('title', max: 160),
      'description': body.optString('description', max: 1000) ?? '',
      'hours': (body.optInt('hours') ?? 1).clamp(0, 500).toInt(),
      'assigneeId': assignee,
      'status': TaskStatus.todo.wire,
      'sprint': body.optInt('sprint') ?? 1,
      'pr': null,
    };
    await db.tasks.put(task);
    return jsonOk(taskJson(db, task), status: 201);
  }

  Future<Response> _updateTask(Request request, String id) async {
    final p = requireWrite(request, Feature.projectTasks);
    final t = db.tasks.byId(id);
    final project = db.projects.byId(t?.strOrNull('projectId'));
    if (t == null || project == null || !_canSee(p, project)) throw ApiError.notFound('Tarefa não encontrada.');
    final body = await readJson(request);
    final statusIn = body.optString('status', max: 20);
    if (statusIn != null) {
      final status = TaskStatus.parse(statusIn);
      if (status.wire != statusIn) throw ApiError.unprocessable('Situação inválida.', 'invalid_status');
      if (status == TaskStatus.done && t.str('status') != 'done') {
        t['doneAt'] = isoUtc(ctx.clock.now());
      } else if (status != TaskStatus.done) {
        t.remove('doneAt');
      }
      t['status'] = status.wire;
    }
    final title = body.optString('title', max: 160);
    if (title != null) t['title'] = title;
    if (body.containsKey('assigneeId')) {
      final a = body.optString('assigneeId', max: 60);
      if (a != null && db.users.byId(a) == null) throw ApiError.unprocessable('Pessoa inválida.', 'invalid_assignee');
      t['assigneeId'] = a;
    }
    final hours = body.optInt('hours');
    if (hours != null) t['hours'] = hours.clamp(0, 500).toInt();
    await db.tasks.put(t);
    return jsonOk(taskJson(db, t));
  }

  // --------------------------------------------------------- visão do PO
  Response _poOverview(Request request) {
    final p = requireRead(request, Feature.projectRegistry);
    final now = ctx.clock.now();
    final mine = [
      for (final x in db.projects.all)
        if (x.str('poId') == p.id && _tabOf(x) != 'concluidos' && _tabOf(x) != 'fila') x,
    ];
    final ids = mine.map((x) => x.id).toSet();
    final acceptances = [
      for (final a in db.acceptances.all)
        if (ids.contains(a.str('projectId')) && a.str('status', 'pending') == 'pending') _acceptanceJson(a),
    ];
    final backlog = [for (final b in db.backlog.all) if (ids.contains(b.str('projectId'))) _backlogJson(b)];
    const rank = {'Alto': 3, 'Médio': 2, 'Baixo': 1, 'Alta': 3, 'Média': 2, 'Baixa': 1};
    backlog.sort((a, b) {
      final sa = (rank[a['value']] ?? 0) * (rank[a['urgency']] ?? 0);
      final sb = (rank[b['value']] ?? 0) * (rank[b['urgency']] ?? 0);
      return sb.compareTo(sa);
    });
    final changes = [
      for (final c in db.changes.all)
        if (ids.contains(c.str('projectId')) && c.str('status') == 'Pedida') _changeJson(c),
    ];
    final teamIds = {for (final x in mine) ...x.strings('teamIds')};
    final capacity = <Map<String, Object?>>[];
    var used = 0;
    var cap = 0;
    for (final uid in teamIds) {
      final c = db.settings.byId('cap_${uid.substring(2)}');
      if (c == null) continue;
      used += c.integer('used');
      cap += c.integer('capacity');
      capacity.add({
        'userId': uid,
        'name': db.users.byId(uid)?.str('name') ?? '',
        'used': c.integer('used'),
        'capacity': c.integer('capacity'),
      });
    }
    final sprint = db.tasks.all.fold<int>(0, (a, t) => t.integer('sprint') > a ? t.integer('sprint') : a);
    final onTime = mine.where((x) => x.str('status') == 'no_prazo').length;
    final decisions = acceptances.length + db.priorityRequests.where((r) => r.str('status', 'open') == 'open').length;
    return jsonOk({
      'projects': [for (final x in mine) projectJson(db, x, now)],
      'acceptances': acceptances,
      'backlog': backlog,
      'changes': changes,
      'capacity': capacity,
      'capacityUsed': used,
      'capacityTotal': cap,
      'sprint': sprint == 0 ? 1 : sprint,
      'onTime': onTime,
      'decisions': decisions,
    });
  }

  // ------------------------------------------------------------ backlog
  Future<Response> _createBacklog(Request request) async {
    final p = requireWrite(request, Feature.projectRegistry);
    final body = await readJson(request);
    final projectId = body.reqString('projectId', max: 60);
    final project = db.projects.byId(projectId);
    if (project == null || !_canSee(p, project)) throw ApiError.notFound('Projeto não encontrado.');
    const levels = {'Alto', 'Médio', 'Baixo'};
    const urgencies = {'Alta', 'Média', 'Baixa'};
    final value = body.optString('value', max: 10) ?? 'Médio';
    final urgency = body.optString('urgency', max: 10) ?? 'Média';
    if (!levels.contains(value) || !urgencies.contains(urgency)) {
      throw ApiError.unprocessable('Valor ou urgência inválidos.', 'invalid_level');
    }
    final item = <String, Object?>{
      'id': newId('b_'),
      'title': body.reqString('title', max: 160),
      'projectId': projectId,
      'origin': body.optString('origin', max: 120) ?? 'Cadastro manual',
      'value': value,
      'urgency': urgency,
      'effort': (body.optInt('effort') ?? 1).clamp(0, 500).toInt(),
    };
    await db.backlog.put(item);
    return jsonOk(_backlogJson(item), status: 201);
  }

  Future<Response> _toSprint(Request request, String id) async {
    final p = requireWrite(request, Feature.projectTasks);
    final b = db.backlog.byId(id);
    final project = db.projects.byId(b?.strOrNull('projectId'));
    if (b == null || project == null || !_canSee(p, project)) throw ApiError.notFound('Item não encontrado.');
    final key = nextTaskKey(db, project);
    final sprint = db.tasks.all
        .where((t) => t.str('projectId') == project.id)
        .fold<int>(1, (a, t) => t.integer('sprint') > a ? t.integer('sprint') : a);
    final task = <String, Object?>{
      'id': 't_$key',
      'key': key,
      'projectId': project.id,
      'title': b.str('title'),
      'description': 'Origem: ${b.str('origin')}',
      'hours': b.integer('effort'),
      'assigneeId': null,
      'status': TaskStatus.todo.wire,
      'sprint': sprint,
      'pr': null,
    };
    await db.tasks.put(task);
    await db.backlog.remove(id);
    return jsonOk(taskJson(db, task), status: 201);
  }

  // -------------------------------------------------------------- mudanças
  Future<Response> _createChange(Request request) async {
    final p = requireWrite(request, Feature.projectRegistry);
    final body = await readJson(request);
    final project = db.projects.byId(body.reqString('projectId', max: 60));
    if (project == null || !_canSee(p, project)) throw ApiError.notFound('Projeto não encontrado.');
    final c = <String, Object?>{
      'id': newId('m_'),
      'projectId': project.id,
      'kind': body.optString('kind', max: 30) ?? 'Alteração',
      'title': body.reqString('title', max: 160),
      'when': body.optString('when', max: 80) ?? '',
      'status': 'Pedida',
      'createdAt': isoUtc(ctx.clock.now()),
    };
    await db.changes.put(c);
    return jsonOk(_changeJson(c), status: 201);
  }

  Future<Response> _changeStatus(Request request, String id) async {
    final p = requireWrite(request, Feature.projectRegistry);
    final c = db.changes.byId(id);
    final project = db.projects.byId(c?.strOrNull('projectId'));
    if (c == null || project == null || !_canSee(p, project)) throw ApiError.notFound('Alteração não encontrada.');
    final body = await readJson(request);
    final status = body.reqString('status', max: 20);
    if (!const {'Pedida', 'Aprovada', 'Recusada', 'Feita'}.contains(status)) {
      throw ApiError.unprocessable('Situação inválida.', 'invalid_status');
    }
    c['status'] = status;
    await db.changes.put(c);
    return jsonOk(_changeJson(c));
  }

  // ----------------------------------------------------- pedidos de prioridade
  Map<String, Object?> _requestJson(DocMap r, DateTime now) {
    final project = db.projects.byId(r.strOrNull('projectId'));
    final over = db.projects.byId(r.strOrNull('overProjectId'));
    String d(int? days) => days == null ? '' : dateOnly(dayStart(now).add(Duration(days: days)));
    return {
      'id': r.id,
      'projectId': r.str('projectId'),
      'projectName': project?.str('name') ?? '',
      'overProjectId': r.str('overProjectId'),
      'overProjectName': over?.str('name') ?? '',
      'requesterId': r.str('requesterId'),
      'requesterName': db.users.byId(r.strOrNull('requesterId'))?.str('name') ?? '',
      'requesterUnit': db.units.byId(project?.strOrNull('unitId'))?.str('name') ?? '',
      'reason': r.str('reason'),
      'status': r.str('status', 'open'),
      'enterFrom': r.containsKey('enterFromDate') ? r.str('enterFromDate') : d(r.integer('enterFromDays')),
      'enterTo': r.containsKey('enterToDate') ? r.str('enterToDate') : d(r.integer('enterToDays')),
      'pausedFrom': r.containsKey('pausedFromDate') ? r.str('pausedFromDate') : d(r.integer('pausedFromDays')),
      'pausedTo': r.containsKey('pausedToDate') ? r.str('pausedToDate') : d(r.integer('pausedToDays')),
      'createdAt': r.str('createdAt'),
    };
  }

  Response _requests(Request request) {
    final p = principalOf(request);
    if (!Permissions.of(p.role, Feature.priorityRequests).canRead &&
        !Permissions.of(p.role, Feature.priorityRequests).canRequest) {
      throw ApiError.forbidden();
    }
    final now = ctx.clock.now();
    final status = request.url.queryParameters['status'] ?? 'open';
    return jsonOk({
      'items': [
        for (final r in db.priorityRequests.all)
          if (r.str('status', 'open') == status) _requestJson(r, now),
      ],
      'canDecide': Permissions.canWrite(p.role, Feature.priorityRequests),
    });
  }

  Future<Response> _createRequest(Request request) async {
    final p = principalOf(request);
    final access = Permissions.of(p.role, Feature.priorityRequests);
    if (!access.canRequest && !access.canWrite) throw ApiError.forbidden();
    final body = await readJson(request);
    final project = db.projects.byId(body.reqString('projectId', max: 60));
    final over = db.projects.byId(body.reqString('overProjectId', max: 60));
    if (project == null || over == null || project.id == over.id) {
      throw ApiError.unprocessable('Escolha dois projetos diferentes.', 'invalid_projects');
    }
    if (!_canSee(p, project)) throw ApiError.forbidden();
    final now = ctx.clock.now();
    final enterFrom = project.str('dueDate');
    final pausedFrom = over.str('dueDate');
    final shorter = DateTime.tryParse(enterFrom)?.subtract(const Duration(days: 4)) ?? now;
    final longer = DateTime.tryParse(pausedFrom)?.add(const Duration(days: 14)) ?? now;
    final r = <String, Object?>{
      'id': newId('r_'),
      'projectId': project.id,
      'overProjectId': over.id,
      'requesterId': p.id,
      'reason': body.reqString('reason', max: 300),
      'status': 'open',
      'enterFromDate': enterFrom,
      'enterToDate': dateOnly(shorter.isBefore(now) ? now : shorter),
      'pausedFromDate': pausedFrom,
      'pausedToDate': dateOnly(longer),
      'createdAt': isoUtc(now),
    };
    await db.priorityRequests.put(r);
    await ctx.notifier.send(
      event: 'priority',
      title: '${project.str('name')} quer passar à frente de ${over.str('name')}',
      body: 'Pedido de ${p.user.str('name')}: ${r.str('reason')}',
      link: '/projetos',
      roles: {UserRole.diretoria, UserRole.gestao},
      unitIds: {project.str('unitId'), over.str('unitId')},
      decision: true,
      exceptUserId: p.id,
    );
    return jsonOk(_requestJson(r, now), status: 201);
  }

  Future<Response> _decideRequest(Request request, String id) async {
    final p = requireWrite(request, Feature.priorityRequests);
    final r = db.priorityRequests.byId(id);
    if (r == null || r.str('status', 'open') != 'open') throw ApiError.notFound('Pedido não encontrado.');
    final project = db.projects.byId(r.strOrNull('projectId'));
    final over = db.projects.byId(r.strOrNull('overProjectId'));
    if (project == null || over == null) throw ApiError.notFound('Pedido não encontrado.');
    final scope = visibleUnitIds(db, p.user);
    if (!scope.contains(project.str('unitId')) && !scope.contains(over.str('unitId'))) throw ApiError.forbidden();
    final body = await readJson(request);
    final approve = body.optBool('approve') ?? false;
    final now = ctx.clock.now();
    final view = _requestJson(r, now);
    r['status'] = approve ? 'approved' : 'refused';
    r['decidedBy'] = p.id;
    r['decidedAt'] = isoUtc(now);
    await db.priorityRequests.put(r);
    if (approve) {
      project['dueDate'] = view['enterTo'];
      over['dueDate'] = view['pausedTo'];
      await db.projects.put(project);
      await db.projects.put(over);
    }
    await ctx.gamification.award(p.user, 'decisions', 15);
    await ctx.notifier.send(
      event: 'priority',
      title: approve ? 'Pedido aprovado: ${project.str('name')}' : 'Pedido recusado: ${project.str('name')}',
      body: approve ? 'Novo prazo ${project.str('dueDate')}.' : 'A ordem dos projetos continua como estava.',
      link: '/projetos/${project.id}',
      userIds: [r.str('requesterId'), project.str('poId'), over.str('poId')],
      exceptUserId: p.id,
    );
    return jsonOk(_requestJson(r, now));
  }
}
