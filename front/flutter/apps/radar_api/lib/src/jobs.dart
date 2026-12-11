import 'dart:async';

import 'package:radar_core/radar_core.dart';

import 'context.dart';
import 'domain/metrics.dart';
import 'store/db.dart';
import 'util/clock.dart';

/// Tarefas em segundo plano: publicação automática, resumo semanal e limpeza.
class Jobs {
  Jobs(this.ctx);

  final ApiContext ctx;
  Timer? _timer;

  Db get db => ctx.db;

  void start({Duration every = const Duration(minutes: 5)}) {
    _timer?.cancel();
    _timer = Timer.periodic(every, (_) {
      tick().catchError((Object e) {
        // Falha numa rodada não derruba o servidor; a próxima tenta de novo.
        print('[jobs] erro: ${e.runtimeType}');
      });
    });
  }

  void stop() => _timer?.cancel();

  Future<void> tick() async {
    await autoPublish();
    await weeklyDigest();
    await cleanup();
  }

  /// Publica sozinho o que ficou sem revisão além do prazo dos ajustes.
  Future<int> autoPublish() async {
    final s = db.settings.byId('app');
    if (s == null || !s.flag('autoPublish', true)) return 0;
    final limit = Duration(hours: s.integer('autoPublishHours', 24));
    final now = ctx.clock.now();
    var n = 0;
    for (final d in db.deliveries.where((d) => d.str('state') == 'pending')) {
      final at = parseIso(d['createdAt']);
      if (at != null && now.difference(at) >= limit) {
        d['state'] = 'published';
        d['publishedAt'] = isoUtc(now);
        d['autoPublished'] = true;
        await db.deliveries.put(d);
        n++;
      }
    }
    return n;
  }

  /// Segunda-feira, a partir das 8h (horário do servidor), uma vez por semana.
  Future<bool> weeklyDigest() async {
    final now = ctx.clock.now().toLocal();
    final s = db.settings.byId('app');
    if (s == null) return false;
    if (now.weekday != s.integer('weeklyDigestDay', 1) || now.hour < s.integer('weeklyDigestHour', 8)) {
      return false;
    }
    final key = '${now.year}-W${isoWeek(now)}';
    if (s.str('lastDigestWeek') == key) return false;
    s['lastDigestWeek'] = key;
    await db.settings.put(s);
    final all = {for (final u in db.units.all) u.id};
    final dash = dashboardJson(db, all, ctx.clock.now(), allUnits: true);
    final k = dash['kpis']! as Map<String, Object?>;
    await ctx.notifier.send(
      event: 'weekly',
      title: 'Resumo semanal do Radar',
      body: '${k['deliveries']} entregas · ${k['onTimePct']}% no prazo · '
          '${k['atRisk']} em risco · ${k['overlaps']} sobreposições abertas.',
      link: '/painel/diretoria',
      roles: {UserRole.diretoria, UserRole.gestao},
    );
    return true;
  }

  /// Remove sessões, códigos e convites vencidos.
  Future<void> cleanup() async {
    final now = ctx.clock.now();
    bool expired(DocMap d, [String key = 'expiresAt']) {
      final t = parseIso(d[key]);
      return t != null && !t.isAfter(now);
    }

    for (final d in db.sessions.where(expired)) {
      await db.sessions.remove(d.id);
    }
    for (final d in db.resetCodes.where(expired)) {
      await db.resetCodes.remove(d.id);
    }
    for (final d in db.resetTokens.where(expired)) {
      await db.resetTokens.remove(d.id);
    }
    for (final d in db.oauthCodes.where(expired)) {
      await db.oauthCodes.remove(d.id);
    }
    for (final d in db.invites.where(expired)) {
      await db.invites.remove(d.id);
    }
  }
}
