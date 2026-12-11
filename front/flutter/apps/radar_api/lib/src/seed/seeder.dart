import 'dart:convert';

import 'package:radar_core/radar_core.dart';

import '../auth/password_hasher.dart';
import '../config.dart';
import '../domain/users.dart';
import '../store/db.dart';
import '../util/clock.dart';
import 'seed_json.dart';

/// Carrega os dados de demonstração (datas relativas a "agora") e cria o
/// administrador inicial. Só roda quando o banco está vazio.
class Seeder {
  Seeder({required this.db, required this.config, required this.hasher, this.clock = const Clock()});

  final Db db;
  final AppConfig config;
  final PasswordHasher hasher;
  final Clock clock;

  Future<void> run() async {
    if (db.users.isEmpty) {
      if (config.seedDemo) {
        await _demo();
      } else {
        await _bootstrapAdmin();
      }
    }
    await _ensureSettings();
  }

  Future<void> _ensureSettings() async {
    if (db.settings.byId('app') == null) {
      await db.settings.put(<String, Object?>{
        'id': 'app',
        'aiEnabled': true,
        'aiSummaries': true,
        'aiOverlaps': true,
        'aiRiskSuggestions': true,
        'weeklyDigestDay': 1,
        'weeklyDigestHour': 8,
        'lastDigestWeek': '',
      });
    }
  }

  Future<void> _bootstrapAdmin() async {
    final email = config.bootstrapAdminEmail;
    final password = config.bootstrapAdminPassword;
    if (email == null || password == null) return;
    final username = (config.bootstrapAdminUsername ?? email.split('@').first).toLowerCase();
    await db.users.put(newUserDoc(
      name: 'Administrador',
      username: username,
      email: email,
      role: UserRole.diretoria,
      unitIds: const [],
      passwordHash: hasher.hash(password),
      now: clock.now(),
    ));
  }

  /// Telefones guardados no formato normalizado (+55DDDNUMERO).
  String? _phone(String? raw) => raw == null ? null : (normalizeBrPhone(raw) ?? raw);

  DateTime _ago(num hours) => clock.now().subtract(Duration(minutes: (hours * 60).round()));
  String _iso(DateTime d) => isoUtc(d);
  String _day(int daysFromToday) =>
      isoUtc(dayStart(clock.now()).add(Duration(days: daysFromToday))).substring(0, 10);

  Future<void> _demo() async {
    final seed = jsonDecode(seedJson) as Map<String, Object?>;
    List<DocMap> list(String key) =>
        [for (final e in seed[key]! as List) (e as Map).cast<String, Object?>()];

    final now = clock.now();
    final demoHash = hasher.hash(config.demoPassword);
    String uid(Object? username) => 'u_$username';

    for (final u in list('users')) {
      final role = UserRole.tryParse(u['role'] as String?) ?? UserRole.desenvolvedor;
      final username = u['username']! as String;
      final doc = newUserDoc(
        name: u['name']! as String,
        username: username,
        email: '$username@novacode.com.br',
        role: role,
        unitIds: [for (final x in (u['units'] as List? ?? const [])) '$x'],
        passwordHash: demoHash,
        jobTitle: u['job'] as String?,
        phone: _phone(u['phone'] as String?),
        now: now,
      );
      doc['id'] = uid(username);
      doc['lastAccessAt'] = _iso(_ago((u['accessHoursAgo'] as num?) ?? 0));
      await db.users.put(doc);
    }

    for (final u in list('units')) {
      final syncAt = _ago((u['syncHoursAgo'] as num?) ?? 0);
      await db.units.put({...u, 'syncedAt': _iso(syncAt)}..remove('syncHoursAgo'));
      await db.sources.put(<String, Object?>{
        'id': 's_${u['id']}',
        'unitId': u['id'],
        'tool': u['tool'],
        'address': u['address'],
        'reads': u['reads'],
        'lastSyncAt': _iso(syncAt),
        'eventsToday': u['eventsToday'],
        'connected': true,
        'demo': true,
        'createdAt': _iso(now.subtract(const Duration(days: 60))),
      });
    }

    for (final g in list('goals')) {
      await db.goals.put(g);
    }

    for (final i in list('initiatives')) {
      final doc = <String, Object?>{...i};
      doc['dueDate'] = _day((i['dueDays']! as num).toInt());
      doc['lastDeliveryAt'] = _iso(_ago((i['lastDeliveryHoursAgo'] as num?) ?? 0));
      doc.remove('dueDays');
      doc.remove('lastDeliveryHoursAgo');
      await db.initiatives.put(doc);
    }

    var n = 0;
    for (final d in list('deliveries')) {
      n++;
      final doc = <String, Object?>{...d};
      doc['id'] = 'd${n.toString().padLeft(2, '0')}';
      doc['createdAt'] = _iso(_ago((d['hoursAgo']! as num)));
      doc['authorId'] = uid(d['author']);
      doc.remove('hoursAgo');
      doc.remove('author');
      await db.deliveries.put(doc);
    }

    for (final o in list('overlaps')) {
      final doc = <String, Object?>{...o};
      doc['createdAt'] = _iso(_ago((o['createdHoursAgo']! as num)));
      doc['decision'] = null;
      doc.remove('createdHoursAgo');
      await db.overlaps.put(doc);
    }

    for (final p in list('projects')) {
      final doc = <String, Object?>{...p};
      doc['poId'] = uid(p['po']);
      doc['requesterId'] = uid(p['requester']);
      doc['teamIds'] = [for (final t in (p['team'] as List? ?? const [])) uid(t)];
      doc['origDueDate'] = _day((p['origDueDays']! as num).toInt());
      doc['dueDate'] = _day((p['curDueDays']! as num).toInt());
      doc['startDate'] = _day(-((p['startedDaysAgo'] as num?) ?? 0).toInt());
      doc['createdAt'] = _iso(_ago(((p['startedDaysAgo'] as num?) ?? 0) * 24));
      for (final k in ['po', 'requester', 'team', 'origDueDays', 'curDueDays', 'startedDaysAgo']) {
        doc.remove(k);
      }
      await db.projects.put(doc);
    }

    var doneIndex = 0;
    for (final t in list('tasks')) {
      final doc = <String, Object?>{...t};
      if (t['status'] == 'done') {
        doneIndex++;
        doc['doneAt'] = _iso(_ago(24.0 * doneIndex));
      }
      doc['id'] = 't_${t['key']}';
      doc['assigneeId'] = uid(t['assignee']);
      doc.remove('assignee');
      await db.tasks.put(doc);
    }

    for (final c in list('changes')) {
      await db.changes.put({...c, 'createdAt': _iso(_ago(48))});
    }
    for (final a in list('acceptances')) {
      final doc = <String, Object?>{...a};
      doc['createdAt'] = _iso(_ago((a['hoursAgo']! as num)));
      doc.remove('hoursAgo');
      await db.acceptances.put(doc);
    }
    for (final r in list('priorityRequests')) {
      final doc = <String, Object?>{...r};
      doc['requesterId'] = uid(r['requester']);
      doc['createdAt'] = _iso(_ago(5));
      doc.remove('requester');
      await db.priorityRequests.put(doc);
    }
    for (final b in list('backlog')) {
      await db.backlog.put(b);
    }
    for (final c in list('capacity')) {
      await db.settings.put(<String, Object?>{
        'id': 'cap_${c['username']}',
        'userId': uid(c['username']),
        'used': c['used'],
        'capacity': c['capacity'],
      });
    }

    var k = 0;
    for (final nt in list('notifications')) {
      k++;
      await db.notifications.put(<String, Object?>{
        'id': 'n_seed$k',
        'userId': uid(nt['to']),
        'event': nt['kind'],
        'title': nt['title'],
        'body': nt['body'],
        'hint': nt['hint'],
        'link': nt['link'],
        'decision': nt['kind'] == 'priority' || nt['kind'] == 'overlap',
        'read': nt['read'] == true,
        'createdAt': _iso(_ago((nt['hoursAgo']! as num))),
      });
    }

    final meta = (seed['meta']! as Map).cast<String, Object?>();
    await db.settings.put({
      ...meta,
      'id': 'meta',
      'summariesToday': ((seed['sourcesExtra'] as Map?)?['summariesToday']) ?? 0,
    });
  }
}
