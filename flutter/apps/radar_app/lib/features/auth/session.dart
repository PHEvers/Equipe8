import 'package:radar_core/radar_core.dart';

import '../../core/network/json.dart';

/// Preferências da pessoa (tema, página inicial, avisos).
class UserPrefs {
  const UserPrefs({required this.theme, required this.homePage, required this.density, required this.notify});

  final String theme;
  final String homePage;
  final String density;

  /// evento -> {app: bool, email: bool}
  final Map<String, Map<String, bool>> notify;

  factory UserPrefs.fromJson(Json json) {
    final raw = json.obj('notify');
    return UserPrefs(
      theme: json.s('theme', 'dark'),
      homePage: json.s('homePage', '/painel/diretoria'),
      density: json.s('density', 'comfortable'),
      notify: {
        for (final e in raw.entries)
          if (e.value is Map)
            e.key: {'app': (e.value as Map)['app'] == true, 'email': (e.value as Map)['email'] == true},
      },
    );
  }
}

class CurrentUser {
  const CurrentUser({
    required this.id,
    required this.name,
    required this.username,
    required this.email,
    required this.role,
    required this.unitIds,
    required this.unitNames,
    required this.allUnits,
    required this.jobTitle,
    required this.phone,
    required this.githubLogin,
    required this.initials,
    required this.hasPassword,
    required this.providers,
    required this.prefs,
  });

  final String id;
  final String name;
  final String username;
  final String email;
  final UserRole role;
  final List<String> unitIds;
  final List<String> unitNames;
  final bool allUnits;
  final String jobTitle;
  final String phone;
  final String githubLogin;
  final String initials;
  final bool hasPassword;
  final List<String> providers;
  final UserPrefs prefs;

  factory CurrentUser.fromJson(Json json) {
    return CurrentUser(
      id: json.s('id'),
      name: json.s('name'),
      username: json.s('username'),
      email: json.s('email'),
      role: UserRole.tryParse(json.sOrNull('role')) ?? UserRole.desenvolvedor,
      unitIds: json.strings('unitIds'),
      unitNames: json.strings('unitNames'),
      allUnits: json.b('allUnits'),
      jobTitle: json.s('jobTitle'),
      phone: json.s('phone'),
      githubLogin: json.s('githubLogin'),
      initials: json.s('initials', '?'),
      hasPassword: json.b('hasPassword'),
      providers: json.strings('providers'),
      prefs: UserPrefs.fromJson(json.obj('prefs')),
    );
  }

  String get firstName {
    final parts = name.trim().split(RegExp(r'\s+'));
    return parts.isEmpty ? name : parts.first;
  }
}

/// Conquistas e sequência (perfil, popover do usuário).
class Gamification {
  const Gamification({
    required this.points,
    required this.level,
    required this.levelName,
    required this.pointsToNext,
    required this.levelProgress,
    required this.streak,
    required this.record,
    required this.badges,
  });

  final int points;
  final int level;
  final String levelName;
  final int pointsToNext;
  final double levelProgress;
  final int streak;
  final int record;
  final List<Json> badges;

  factory Gamification.fromJson(Json json) => Gamification(
    points: json.i('points'),
    level: json.i('level', 1),
    levelName: json.s('levelName', 'Iniciante'),
    pointsToNext: json.i('pointsToNext'),
    levelProgress: json.n('levelProgress'),
    streak: json.i('streak'),
    record: json.i('record'),
    badges: json.list('badges'),
  );

  int get earned => badges.where((b) => b.b('earned')).length;
}

/// Quem está logado e o que pode fazer.
class Session {
  const Session({required this.user, required this.gamification, required this.permissions});

  final CurrentUser user;
  final Gamification gamification;
  final Map<Feature, Access> permissions;

  factory Session.fromJson(Json json) {
    final raw = json.obj('permissions');
    final perms = <Feature, Access>{};
    for (final f in Feature.values) {
      final access = raw.obj(f.name).s('access');
      perms[f] = Access.values.firstWhere((a) => a.name == access, orElse: () => Access.none);
    }
    return Session(
      user: CurrentUser.fromJson(json.obj('user')),
      gamification: Gamification.fromJson(json.obj('gamification')),
      permissions: perms,
    );
  }

  Access access(Feature f) => permissions[f] ?? Access.none;
  bool canRead(Feature f) => access(f).canRead;
  bool canWrite(Feature f) => access(f).canWrite;
  UserRole get role => user.role;
}
