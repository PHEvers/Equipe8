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
import '../util/ids.dart';

final RegExp _hexColor = RegExp(r'^#[0-9a-fA-F]{6}$');

/// Configurações: pessoas, perfis, unidades, objetivos (estratégia) e ajustes.
class WorkspaceRoutes {
  WorkspaceRoutes(this.ctx);

  final ApiContext ctx;

  Db get db => ctx.db;

  Router get router {
    final r = Router();
    r.get('/people', _people);
    r.post('/people/invite', _invite);
    r.patch('/people/<id>', _updatePerson);
    r.delete('/invites/<id>', _revokeInvite);
    r.get('/roles', _roles);
    r.post('/units', _createUnit);
    r.patch('/units/<id>', _updateUnit);
    r.get('/goals', _goals);
    r.post('/goals', _createGoal);
    r.patch('/goals/<id>', _updateGoal);
    r.delete('/goals/<id>', _deleteGoal);
    r.patch('/initiatives/<id>', _updateInitiative);
    r.get('/settings', _settings);
    r.patch('/settings', _updateSettings);
    return r;
  }

  // ------------------------------------------------------------ pessoas
  Set<String> _peopleScope(Principal p) => visibleUnitIds(db, p.user);

  bool _canSeePerson(Principal p, DocMap u) {
    if (Permissions.seesAllUnits(p.role)) return true;
    final mine = _peopleScope(p);
    return u.strings('unitIds').any(mine.contains) || u.id == p.id;
  }

  Response _people(Request request) {
    final p = requireRead(request, Feature.people);
    final q = request.url.queryParameters;
    final text = (q['q'] ?? '').trim().toLowerCase();
    final role = UserRole.tryParse(q['role']);
    var list = [
      for (final u in db.users.all)
        if (_canSeePerson(p, u)) u,
    ];
    if (role != null) list = list.where((u) => roleOf(u) == role).toList();
    if (text.isNotEmpty) {
      list = list
          .where((u) =>
              u.str('name').toLowerCase().contains(text) || u.str('email').contains(text))
          .toList();
    }
    list.sort((a, b) {
      final c = roleOf(a).index.compareTo(roleOf(b).index);
      return c != 0 ? c : a.str('name').compareTo(b.str('name'));
    });
    final pageSize = (int.tryParse(q['pageSize'] ?? '') ?? 10).clamp(1, 100).toInt();
    final page = (int.tryParse(q['page'] ?? '') ?? 1).clamp(1, 1000).toInt();
    final start = (page - 1) * pageSize;
    final slice = start >= list.length ? <DocMap>[] : list.skip(start).take(pageSize).toList();
    final now = ctx.clock.now();
    final invites = [
      for (final i in db.invites.all)
        if ((parseIso(i['expiresAt']) ?? now).isAfter(now) &&
            (Permissions.seesAllUnits(p.role) ||
                i.strings('unitIds').any(_peopleScope(p).contains)))
          {
            'id': i.id,
            'email': i.str('email'),
            'role': i.str('role'),
            'unitNames': [
              for (final id in i.strings('unitIds'))
                if (db.units.byId(id) != null) db.units.byId(id)!.str('name'),
            ],
            'expiresAt': i.str('expiresAt'),
          },
    ];
    return jsonOk({
      'items': [for (final u in slice) publicUser(db, u)],
      'total': list.length,
      'page': page,
      'pageSize': pageSize,
      'invites': invites,
      'canEdit': Permissions.canWrite(p.role, Feature.people),
    });
  }

  Future<Response> _invite(Request request) async {
    final p = requireWrite(request, Feature.people);
    final body = await readJson(request);
    final role = UserRole.tryParse(body.optString('role', max: 20));
    if (role == null) throw ApiError.unprocessable('Escolha o perfil.', 'invalid_role');
    final result = await ctx.auth.invite(
      by: p,
      emails: body.stringList('emails'),
      role: role,
      unitIds: body.stringList('unitIds'),
    );
    return jsonOk(result, status: 201);
  }

  Future<Response> _revokeInvite(Request request, String id) async {
    final p = requireWrite(request, Feature.people);
    final inv = db.invites.byId(id);
    if (inv == null) throw ApiError.notFound('Convite não encontrado.');
    if (!Permissions.seesAllUnits(p.role) &&
        !inv.strings('unitIds').any(_peopleScope(p).contains)) {
      throw ApiError.forbidden();
    }
    await db.invites.remove(id);
    return jsonOk({'ok': true});
  }

  Future<Response> _updatePerson(Request request, String id) async {
    final p = requireWrite(request, Feature.people);
    final u = db.users.byId(id);
    if (u == null || !_canSeePerson(p, u)) throw ApiError.notFound('Pessoa não encontrada.');
    final body = await readJson(request);
    final isDirector = Permissions.seesAllUnits(p.role);

    final roleIn = body.optString('role', max: 20);
    if (roleIn != null) {
      final newRole = UserRole.tryParse(roleIn);
      if (newRole == null) throw ApiError.unprocessable('Perfil inválido.', 'invalid_role');
      if (!isDirector &&
          (newRole == UserRole.diretoria || newRole == UserRole.gestao || roleOf(u) == UserRole.diretoria)) {
        throw ApiError.forbidden('Só a diretoria altera estes perfis.');
      }
      if (u.id == p.id && newRole != roleOf(u)) {
        throw ApiError.forbidden('Você não pode mudar o seu próprio perfil.');
      }
      if (roleOf(u) == UserRole.diretoria && newRole != UserRole.diretoria && _directorCount() <= 1) {
        throw ApiError.unprocessable('É preciso manter ao menos uma pessoa na diretoria.', 'last_director');
      }
      u['role'] = newRole.name;
    }
    if (body.containsKey('unitIds')) {
      final ids = body.stringList('unitIds');
      for (final x in ids) {
        if (db.units.byId(x) == null) throw ApiError.unprocessable('Unidade inválida.', 'invalid_unit');
        if (!isDirector && !_peopleScope(p).contains(x)) {
          throw ApiError.forbidden('Você só atribui as unidades que coordena.');
        }
      }
      u['unitIds'] = ids;
    }
    final active = body.optBool('active');
    if (active != null) {
      if (u.id == p.id && !active) throw ApiError.forbidden('Você não pode desativar o próprio acesso.');
      if (!active && roleOf(u) == UserRole.diretoria && _directorCount() <= 1) {
        throw ApiError.unprocessable('É preciso manter ao menos uma pessoa na diretoria.', 'last_director');
      }
      u['active'] = active;
      if (!active) await ctx.auth.revokeAllSessions(u.id);
    }
    await db.users.put(u);
    return jsonOk({'user': publicUser(db, u)});
  }

  int _directorCount() =>
      db.users.where((u) => roleOf(u) == UserRole.diretoria && u.flag('active', true)).length;

  Response _roles(Request request) {
    principalOf(request);
    return jsonOk({
      'roles': [
        for (final r in UserRole.values) {'id': r.name, 'label': r.label},
      ],
      'features': [
        for (final f in Feature.values)
          {
            'id': f.name,
            'label': f.label,
            'description': f.description,
            'access': [
              for (final r in UserRole.values)
                {
                  'role': r.name,
                  'access': Permissions.of(r, f).name,
                  'label': Permissions.of(r, f).label,
                },
            ],
          },
      ],
    });
  }

  // ----------------------------------------------------------- unidades
  Future<Response> _createUnit(Request request) async {
    requireWrite(request, Feature.sources);
    final p = principalOf(request);
    if (!Permissions.seesAllUnits(p.role)) throw ApiError.forbidden('Só a diretoria cria unidades.');
    final body = await readJson(request);
    final name = body.reqString('name', max: 80);
    if (db.units.firstWhere((u) => u.str('name').toLowerCase() == name.toLowerCase()) != null) {
      throw ApiError(409, 'unit_exists', 'Já existe uma unidade com este nome.');
    }
    final unit = <String, Object?>{
      'id': newId('un_'),
      'name': name,
      'tool': SourceTool.parse(body.optString('tool', max: 20)).wire,
      'address': body.optString('address', max: 200) ?? '',
      'reads': '',
      'syncedAt': null,
      'weekly': List<int>.filled(10, 0),
      'prevDeliveries': 0,
      'prsInReview': 0,
      'cycleDays': 0,
      'prevCycleDays': 0,
      'eventsToday': 0,
    };
    await db.units.put(unit);
    return jsonOk({'id': unit.id, 'name': name}, status: 201);
  }

  Future<Response> _updateUnit(Request request, String id) async {
    final p = principalOf(request);
    if (!Permissions.seesAllUnits(p.role)) throw ApiError.forbidden('Só a diretoria edita unidades.');
    final u = db.units.byId(id);
    if (u == null) throw ApiError.notFound('Unidade não encontrada.');
    final body = await readJson(request);
    final name = body.optString('name', max: 80);
    if (name != null) u['name'] = name;
    await db.units.put(u);
    return jsonOk({'id': u.id, 'name': u.str('name')});
  }

  // ------------------------------------------------------------ objetivos
  DocMap _goalJson(DocMap g) {
    final inits = db.initiatives.where((i) => i.strOrNull('goalId') == g.id);
    final totalHours = db.initiatives.all.fold<int>(0, (a, i) => a + i.integer('hours'));
    final hours = inits.fold<int>(0, (a, i) => a + i.integer('hours'));
    final avg = inits.isEmpty ? 0 : (inits.fold<int>(0, (a, i) => a + i.integer('progress')) / inits.length).round();
    return {
      'id': g.id,
      'name': g.str('name'),
      'color': g.str('color'),
      'description': g.str('description'),
      'plannedPct': g.integer('planned'),
      'actualPct': totalHours == 0 ? 0 : (hours * 100 / totalHours).round(),
      'hours': hours,
      'initiatives': inits.length,
      'deliveries': inits.fold<int>(0, (a, i) => a + i.integer('deliveries')),
      'avgProgress': avg,
    };
  }

  Response _goals(Request request) {
    final p = requireRead(request, Feature.goals);
    final unmapped = db.initiatives.where((i) => i.strOrNull('goalId') == null);
    final now = ctx.clock.now();
    return jsonOk({
      'items': [for (final g in db.goals.all) _goalJson(g)],
      'unmapped': [for (final i in unmapped) initiativeJson(db, i, now)],
      'unmappedHours': unmapped.fold<int>(0, (a, i) => a + i.integer('hours')),
      'canEdit': Permissions.canWrite(p.role, Feature.goals),
    });
  }

  String _color(Map<String, Object?> body, [String fallback = '#0AA5D3']) {
    final c = body.optString('color', max: 7);
    if (c == null) return fallback;
    if (!_hexColor.hasMatch(c)) throw ApiError.unprocessable('Cor inválida. Use #RRGGBB.', 'invalid_color');
    return c.toUpperCase();
  }

  int _planned(Map<String, Object?> body, int fallback) {
    final v = body.optInt('plannedPct');
    if (v == null) return fallback;
    if (v < 0 || v > 100) throw ApiError.unprocessable('O planejado vai de 0 a 100%.', 'invalid_planned');
    return v;
  }

  Future<Response> _createGoal(Request request) async {
    requireWrite(request, Feature.goals);
    final body = await readJson(request);
    final goal = <String, Object?>{
      'id': newId('g_'),
      'name': body.reqString('name', max: 80),
      'color': _color(body),
      'planned': _planned(body, 0),
      'description': body.optString('description', max: 300) ?? '',
    };
    await db.goals.put(goal);
    return jsonOk(_goalJson(goal), status: 201);
  }

  Future<Response> _updateGoal(Request request, String id) async {
    requireWrite(request, Feature.goals);
    final g = db.goals.byId(id);
    if (g == null) throw ApiError.notFound('Objetivo não encontrado.');
    final body = await readJson(request);
    final name = body.optString('name', max: 80);
    if (name != null) g['name'] = name;
    if (body.containsKey('color')) g['color'] = _color(body, g.str('color'));
    if (body.containsKey('plannedPct')) g['planned'] = _planned(body, g.integer('planned'));
    if (body.containsKey('description')) g['description'] = body.optString('description', max: 300) ?? '';
    await db.goals.put(g);
    return jsonOk(_goalJson(g));
  }

  Future<Response> _deleteGoal(Request request, String id) async {
    requireWrite(request, Feature.goals);
    final g = db.goals.byId(id);
    if (g == null) throw ApiError.notFound('Objetivo não encontrado.');
    for (final i in db.initiatives.where((i) => i.strOrNull('goalId') == id)) {
      i['goalId'] = null;
      await db.initiatives.put(i);
    }
    await db.goals.remove(id);
    return jsonOk({'ok': true});
  }

  /// Liga a iniciativa a um objetivo (corrige "Sem objetivo definido").
  Future<Response> _updateInitiative(Request request, String id) async {
    final p = requireWrite(request, Feature.initiatives);
    final i = db.initiatives.byId(id);
    if (i == null || !visibleUnitIds(db, p.user).contains(i.str('unitId'))) {
      throw ApiError.notFound('Iniciativa não encontrada.');
    }
    final body = await readJson(request);
    if (body.containsKey('goalId')) {
      final goalId = body.optString('goalId', max: 60);
      if (goalId != null && db.goals.byId(goalId) == null) {
        throw ApiError.unprocessable('Objetivo inválido.', 'invalid_goal');
      }
      i['goalId'] = goalId;
    }
    await db.initiatives.put(i);
    return jsonOk(initiativeJson(db, i, ctx.clock.now()));
  }

  // ------------------------------------------------------------ ajustes
  Response _settings(Request request) {
    final p = principalOf(request);
    final s = db.settings.byId('app') ?? <String, Object?>{};
    return jsonOk({
      'aiProvider': ctx.config.aiProvider,
      'aiEnabled': s.flag('aiEnabled', true),
      'aiSummaries': s.flag('aiSummaries', true),
      'aiOverlaps': s.flag('aiOverlaps', true),
      'aiRiskSuggestions': s.flag('aiRiskSuggestions', true),
      'autoPublish': s.flag('autoPublish', true),
      'autoPublishHours': s.integer('autoPublishHours', 24),
      'hideMaintenance': s.flag('hideMaintenance', true),
      'notifyEvents': [
        for (final e in notifyEvents) {'id': e, 'label': notifyEventLabels[e]},
      ],
      'canEdit': Permissions.seesAllUnits(p.role),
    });
  }

  Future<Response> _updateSettings(Request request) async {
    final p = principalOf(request);
    if (!Permissions.seesAllUnits(p.role)) throw ApiError.forbidden('Só a diretoria altera os ajustes.');
    final body = await readJson(request);
    final s = db.settings.byId('app') ?? <String, Object?>{'id': 'app'};
    for (final k in [
      'aiEnabled',
      'aiSummaries',
      'aiOverlaps',
      'aiRiskSuggestions',
      'autoPublish',
      'hideMaintenance',
    ]) {
      final v = body.optBool(k);
      if (v != null) s[k] = v;
    }
    final hours = body.optInt('autoPublishHours');
    if (hours != null) s['autoPublishHours'] = hours.clamp(1, 168).toInt();
    await db.settings.put(s);
    return _settings(request);
  }
}
