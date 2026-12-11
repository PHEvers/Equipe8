import 'package:radar_core/radar_core.dart';

import '../auth/mailer.dart';
import '../store/db.dart';
import '../util/clock.dart';
import '../util/ids.dart';
import 'users.dart';

/// Cria avisos dentro do app e, quando a pessoa pediu, também por e-mail.
class Notifier {
  Notifier({required this.db, required this.mailer, required this.appUrl, this.clock = const Clock()});

  final Db db;
  final Mailer mailer;
  final String appUrl;
  final Clock clock;

  /// [event] é uma das chaves de `notifyEvents` (risk, overlap, ...).
  /// Quem recebe: [userIds] explícitos, ou todas as pessoas dos [roles]
  /// (a diretoria sempre; os outros perfis só se compartilham [unitIds]).
  Future<int> send({
    required String event,
    required String title,
    required String body,
    String? link,
    Iterable<String>? userIds,
    Set<UserRole>? roles,
    Set<String>? unitIds,
    bool decision = false,
    String? exceptUserId,
  }) async {
    final targets = <DocMap>[];
    if (userIds != null) {
      for (final id in userIds) {
        final u = db.users.byId(id);
        if (u != null) targets.add(u);
      }
    } else {
      for (final u in db.users.all) {
        final role = roleOf(u);
        if (roles != null && !roles.contains(role)) continue;
        if (unitIds != null && role != UserRole.diretoria) {
          if (!u.strings('unitIds').any(unitIds.contains)) continue;
        }
        targets.add(u);
      }
    }

    var created = 0;
    final now = clock.now();
    for (final u in targets) {
      if (!u.flag('active', true) || u.id == exceptUserId) continue;
      final pref = u.sub('prefs').sub('notify').sub(event);
      final wantsApp = pref.flag('app', true);
      final wantsEmail = pref.flag('email', false);
      if (wantsApp) {
        await db.notifications.put(<String, Object?>{
          'id': newId('n_'),
          'userId': u.id,
          'event': event,
          'title': title,
          'body': body,
          'link': link,
          'decision': decision,
          'read': false,
          'createdAt': isoUtc(now),
        });
        created++;
      }
      if (wantsEmail) {
        final base = appUrl.endsWith('/') ? appUrl.substring(0, appUrl.length - 1) : appUrl;
        try {
          await mailer.send(
            to: u.str('email'),
            subject: 'Radar: $title',
            text: '$body\n\n${link == null ? base : '$base/#$link'}\n',
          );
        } catch (_) {
          // E-mail é melhor esforço: não derruba a ação que gerou o aviso.
        }
      }
    }
    return created;
  }
}
