import 'package:radar_core/radar_core.dart';
import 'package:shelf/shelf.dart';
import 'package:shelf_router/shelf_router.dart';

import '../auth/auth_service.dart' show AuthService;
import '../auth/guard.dart';
import '../context.dart';
import '../domain/metrics.dart';
import '../domain/users.dart';
import '../store/db.dart';
import '../util/http.dart';

/// Perfil da própria pessoa, sessões, avisos e busca.
class MeRoutes {
  MeRoutes(this.ctx);

  final ApiContext ctx;

  Router get router {
    final r = Router();
    r.get('/me', _me);
    r.patch('/me', _update);
    r.post('/me/password', _password);
    r.get('/me/sessions', _sessions);
    r.post('/me/sessions/revoke-others', _revokeOthers);
    r.delete('/me/sessions/<id>', _revoke);
    r.get('/me/achievements', _achievements);
    r.get('/notifications', _notifications);
    r.post('/notifications/read-all', _readAll);
    r.post('/notifications/<id>/read', _readOne);
    r.get('/search', _search);
    return r;
  }

  Map<String, Object?> _permissions(UserRole role) => {
        for (final f in Feature.values)
          f.name: {
            'label': f.label,
            'access': Permissions.of(role, f).name,
            'accessLabel': Permissions.of(role, f).label,
            'read': Permissions.canRead(role, f),
            'write': Permissions.canWrite(role, f),
          },
      };

  Future<Response> _me(Request request) async {
    final p = principalOf(request);
    await ctx.gamification.touch(p.user);
    return jsonOk({
      'user': publicUser(ctx.db, p.user),
      'gamification': ctx.gamification.summary(p.user),
      'permissions': _permissions(p.role),
    });
  }

  Future<Response> _update(Request request) async {
    final p = principalOf(request);
    final body = await readJson(request);
    final u = p.user;
    final name = body.optString('name', max: 120);
    if (name != null) {
      if (name.length < 2) throw ApiError.unprocessable('Informe seu nome.', 'invalid_name');
      u['name'] = name;
    }
    if (body.containsKey('phone')) {
      // Vazio apaga; preenchido precisa ser um telefone brasileiro válido.
      final phone = body.optString('phone', max: 40);
      u['phone'] = phone == null ? '' : AuthService.parsePhone(phone);
    }
    if (body.containsKey('githubLogin')) {
      u['githubLogin'] = (body.optString('githubLogin', max: 60) ?? '').toLowerCase();
    }
    if (body.containsKey('jobTitle')) u['jobTitle'] = body.optString('jobTitle', max: 80) ?? '';
    final prefsIn = body['prefs'];
    if (prefsIn is Map) {
      final prefs = u.sub('prefs');
      final theme = prefsIn['theme'];
      if (theme != null) {
        if (theme != 'light' && theme != 'dark' && theme != 'system') {
          throw ApiError.unprocessable('Tema inválido.', 'invalid_theme');
        }
        prefs['theme'] = theme;
      }
      final home = prefsIn['homePage'];
      if (home != null) {
        if (home is! String || !home.startsWith('/') || home.length > 80) {
          throw ApiError.unprocessable('Página inicial inválida.', 'invalid_home');
        }
        prefs['homePage'] = home;
      }
      final density = prefsIn['density'];
      if (density != null) {
        if (density != 'comfortable' && density != 'compact') {
          throw ApiError.unprocessable('Densidade inválida.', 'invalid_density');
        }
        prefs['density'] = density;
      }
      final notify = prefsIn['notify'];
      if (notify is Map) {
        final target = prefs.sub('notify');
        for (final event in notifyEvents) {
          final v = notify[event];
          if (v is Map) {
            final e = target.sub(event);
            if (v['app'] is bool) e['app'] = v['app'];
            if (v['email'] is bool) e['email'] = v['email'];
          }
        }
      }
    }
    await ctx.db.users.put(u);
    return jsonOk({'user': publicUser(ctx.db, u)});
  }

  Future<Response> _password(Request request) async {
    final p = principalOf(request);
    final body = await readJson(request);
    await ctx.auth.changePassword(
      p,
      (body['current'] as String?) ?? '',
      (body['next'] as String?) ?? '',
    );
    return jsonOk({'ok': true});
  }

  Response _sessions(Request request) {
    final p = principalOf(request);
    return jsonOk({'items': ctx.auth.sessionsOf(p.id, p.sessionId)});
  }

  Future<Response> _revoke(Request request, String id) async {
    final p = principalOf(request);
    final s = ctx.db.sessions.byId(id);
    if (s == null || s.str('userId') != p.id) throw ApiError.notFound('Sessão não encontrada.');
    await ctx.db.sessions.remove(id);
    return jsonOk({'ok': true});
  }

  Future<Response> _revokeOthers(Request request) async {
    final p = principalOf(request);
    await ctx.auth.revokeAllSessions(p.id, except: p.sessionId);
    return jsonOk({'ok': true});
  }

  Response _achievements(Request request) {
    final p = principalOf(request);
    return jsonOk(ctx.gamification.summary(p.user));
  }

  // ------------------------------------------------------------ avisos
  Map<String, Object?> _notificationJson(DocMap n) => {
        'id': n.id,
        'event': n.str('event'),
        'title': n.str('title'),
        'body': n.str('body'),
        'hint': n.str('hint'),
        'link': n.strOrNull('link'),
        'decision': n.flag('decision'),
        'read': n.flag('read'),
        'createdAt': n.str('createdAt'),
      };

  Response _notifications(Request request) {
    final p = principalOf(request);
    final tab = request.url.queryParameters['tab'] ?? 'all';
    final mine = [
      for (final n in ctx.db.notifications.all)
        if (n.str('userId') == p.id) n,
    ]..sort((a, b) => b.str('createdAt').compareTo(a.str('createdAt')));
    final unread = mine.where((n) => !n.flag('read')).length;
    final filtered = switch (tab) {
      'unread' => mine.where((n) => !n.flag('read')).toList(),
      'decisions' => mine.where((n) => n.flag('decision')).toList(),
      _ => mine,
    };
    return jsonOk({
      'items': [for (final n in filtered.take(50)) _notificationJson(n)],
      'unreadCount': unread,
      'decisionCount': mine.where((n) => n.flag('decision') && !n.flag('read')).length,
    });
  }

  Future<Response> _readAll(Request request) async {
    final p = principalOf(request);
    for (final n in ctx.db.notifications.where((n) => n.str('userId') == p.id && !n.flag('read'))) {
      n['read'] = true;
      await ctx.db.notifications.put(n);
    }
    return jsonOk({'ok': true});
  }

  Future<Response> _readOne(Request request, String id) async {
    final p = principalOf(request);
    final n = ctx.db.notifications.byId(id);
    if (n == null || n.str('userId') != p.id) throw ApiError.notFound();
    n['read'] = true;
    await ctx.db.notifications.put(n);
    return jsonOk({'ok': true});
  }

  // ------------------------------------------------------------- busca
  Response _search(Request request) {
    final p = principalOf(request);
    final q = (request.url.queryParameters['q'] ?? '').trim().toLowerCase();
    if (q.length < 2) return jsonOk({'initiatives': <Object>[], 'projects': <Object>[]});
    final scope = visibleUnitIds(ctx.db, p.user);
    final now = ctx.clock.now();
    final inits = <Map<String, Object?>>[];
    if (Permissions.canRead(p.role, Feature.initiatives)) {
      for (final i in initiativesIn(ctx.db, scope)) {
        if (i.str('name').toLowerCase().contains(q)) {
          final j = initiativeJson(ctx.db, i, now);
          inits.add({
            'id': j['id'],
            'name': j['name'],
            'unitName': j['unitName'],
            'statusLabel': j['statusLabel'],
          });
        }
        if (inits.length >= 6) break;
      }
    }
    final projects = <Map<String, Object?>>[];
    if (Permissions.canRead(p.role, Feature.projectRegistry) ||
        Permissions.canRead(p.role, Feature.projectTasks)) {
      for (final pr in ctx.db.projects.all) {
        if (!scope.contains(pr.str('unitId'))) continue;
        if (pr.str('name').toLowerCase().contains(q)) {
          projects.add({
            'id': pr.id,
            'name': pr.str('name'),
            'unitName': ctx.db.units.byId(pr.strOrNull('unitId'))?.str('name') ?? '',
            'statusLabel': ProjectStatus.parse(pr.strOrNull('status')).label,
          });
        }
        if (projects.length >= 6) break;
      }
    }
    return jsonOk({'initiatives': inits, 'projects': projects});
  }
}
