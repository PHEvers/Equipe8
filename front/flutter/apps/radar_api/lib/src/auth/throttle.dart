import '../util/clock.dart';

class _Entry {
  int failures = 0;
  DateTime? lockedUntil;
  DateTime lastFailure = DateTime.fromMillisecondsSinceEpoch(0, isUtc: true);
}

/// Limita tentativas de login por identificador (usuário ou e-mail digitado),
/// existindo ou não. Assim a resposta não revela quem tem conta.
class LoginThrottle {
  LoginThrottle({
    this.maxAttempts = 3,
    this.lockFor = const Duration(minutes: 15),
    Clock clock = const Clock(),
  }) : _clock = clock;

  final int maxAttempts;
  final Duration lockFor;
  final Clock _clock;
  final Map<String, _Entry> _entries = {};

  /// Tempo restante de bloqueio, ou `null` se pode tentar.
  Duration? lockedFor(String key) {
    final e = _entries[key];
    final until = e?.lockedUntil;
    if (until == null) return null;
    final left = until.difference(_clock.now());
    if (left.isNegative || left == Duration.zero) {
      _entries.remove(key);
      return null;
    }
    return left;
  }

  /// Registra uma falha. Devolve quantas tentativas restam (0 = bloqueou).
  int fail(String key) {
    final now = _clock.now();
    final e = _entries.putIfAbsent(key, _Entry.new);
    if (now.difference(e.lastFailure) > lockFor) e.failures = 0;
    e.failures++;
    e.lastFailure = now;
    if (e.failures >= maxAttempts) {
      e.lockedUntil = now.add(lockFor);
      e.failures = 0;
      return 0;
    }
    if (_entries.length > 10000) {
      _entries.removeWhere((_, v) => now.difference(v.lastFailure) > lockFor);
    }
    return maxAttempts - e.failures;
  }

  void reset(String key) => _entries.remove(key);
}

/// Intervalo mínimo entre pedidos de código para o mesmo e-mail.
class ResendThrottle {
  ResendThrottle({this.wait = const Duration(seconds: 60), Clock clock = const Clock()})
      : _clock = clock;

  final Duration wait;
  final Clock _clock;
  final Map<String, DateTime> _last = {};

  /// Segundos que faltam para poder pedir de novo (0 = pode).
  int remainingSeconds(String key) {
    final last = _last[key];
    if (last == null) return 0;
    final left = wait - _clock.now().difference(last);
    return left.isNegative ? 0 : left.inSeconds + 1;
  }

  void mark(String key) {
    _last[key] = _clock.now();
    if (_last.length > 10000) {
      final now = _clock.now();
      _last.removeWhere((_, v) => now.difference(v) > wait);
    }
  }
}
