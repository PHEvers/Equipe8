import 'package:radar_core/radar_core.dart';

import '../store/db.dart';
import '../util/clock.dart';
import '../util/ids.dart';

/// Eventos que geram aviso. Cada um tem canal no sistema e por e-mail.
const List<String> notifyEvents = ['risk', 'overlap', 'priority', 'source', 'weekly'];

const Map<String, String> notifyEventLabels = {
  'risk': 'Iniciativa entrou em risco ou atraso',
  'overlap': 'Sobreposição detectada entre unidades',
  'priority': 'Pedido de prioridade para decidir',
  'source': 'Fonte de dados sem atualização',
  'weekly': 'Resumo semanal da carteira (segunda, 8h)',
};

const Map<String, List<bool>> _defaultNotify = {
  'risk': [true, true],
  'overlap': [true, true],
  'priority': [true, true],
  'source': [true, false],
  'weekly': [false, true],
};

String defaultHomePage(UserRole role) {
  switch (role) {
    case UserRole.diretoria:
      return '/painel/diretoria';
    case UserRole.gestao:
      return '/painel/gestao';
    case UserRole.po:
      return '/projetos/meus';
    case UserRole.desenvolvedor:
      return '/entregas';
  }
}

DocMap defaultPrefs(UserRole role) => {
      'theme': 'dark',
      'homePage': defaultHomePage(role),
      'density': 'comfortable',
      'notify': {
        for (final e in notifyEvents)
          e: {'app': _defaultNotify[e]![0], 'email': _defaultNotify[e]![1]},
      },
    };

String initialsOf(String name) {
  final parts = name.trim().split(RegExp(r'\s+')).where((p) => p.isNotEmpty).toList();
  if (parts.isEmpty) return '?';
  if (parts.length == 1) return parts.first.substring(0, 1).toUpperCase();
  return (parts.first.substring(0, 1) + parts.last.substring(0, 1)).toUpperCase();
}

final RegExp _usernamePattern = RegExp(r'^[a-z0-9][a-z0-9._-]{2,29}$');

bool isValidUsername(String value) => _usernamePattern.hasMatch(value);

DocMap newUserDoc({
  required String name,
  required String username,
  required String email,
  required UserRole role,
  required List<String> unitIds,
  required DateTime now,
  String? passwordHash,
  String? jobTitle,
  String? phone,
}) {
  return <String, Object?>{
    'id': newId('u_'),
    'name': name,
    'username': username.toLowerCase(),
    'email': email.toLowerCase(),
    'role': role.name,
    'unitIds': unitIds,
    'jobTitle': jobTitle ?? '',
    'phone': phone ?? '',
    'passwordHash': passwordHash,
    'passwordHistory': passwordHash == null ? <String>[] : <String>[passwordHash],
    'passwordChangedAt': isoUtc(now),
    'active': true,
    'createdAt': isoUtc(now),
    'lastAccessAt': isoUtc(now),
    'providers': <String, Object?>{},
    'prefs': defaultPrefs(role),
    'gamification': <String, Object?>{
      'points': 0,
      'streak': 0,
      'record': 0,
      'lastActiveDay': '',
      'activeDays': <String>[],
      'counters': <String, Object?>{},
    },
  };
}

UserRole roleOf(DocMap user) =>
    UserRole.tryParse(user.str('role')) ?? UserRole.desenvolvedor;

/// Unidades que a pessoa enxerga. A diretoria vê todas.
Set<String> visibleUnitIds(Db db, DocMap user) {
  if (Permissions.seesAllUnits(roleOf(user))) {
    return {for (final u in db.units.all) u.id};
  }
  return user.strings('unitIds').toSet();
}

/// Dados da pessoa que vão para o app (nunca inclui hashes).
DocMap publicUser(Db db, DocMap user) {
  final role = roleOf(user);
  final unitIds = user.strings('unitIds');
  final prefs = user.sub('prefs');
  return <String, Object?>{
    'id': user.id,
    'name': user.str('name'),
    'username': user.str('username'),
    'email': user.str('email'),
    'role': role.name,
    'roleLabel': role.label,
    'unitIds': unitIds,
    'unitNames': [
      for (final id in unitIds)
        if (db.units.byId(id) != null) db.units.byId(id)!.str('name'),
    ],
    'allUnits': Permissions.seesAllUnits(role),
    'jobTitle': user.str('jobTitle'),
    'phone': user.str('phone'),
    'githubLogin': user.str('githubLogin'),
    'initials': initialsOf(user.str('name')),
    'active': user.flag('active', true),
    'hasPassword': user.strOrNull('passwordHash') != null,
    'providers': user.sub('providers').keys.toList(),
    'createdAt': user.str('createdAt'),
    'lastAccessAt': user.str('lastAccessAt'),
    'passwordChangedAt': user.str('passwordChangedAt'),
    'prefs': {
      'theme': prefs.str('theme', 'dark'),
      'homePage': prefs.str('homePage', defaultHomePage(role)),
      'density': prefs.str('density', 'comfortable'),
      'notify': prefs.sub('notify'),
    },
  };
}
