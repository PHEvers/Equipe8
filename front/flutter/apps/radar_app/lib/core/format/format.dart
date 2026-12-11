/// Formatação em português do Brasil, sem depender de dados de locale.
abstract final class Fmt {
  /// 1360 -> "1.360"
  static String number(num value) {
    final negative = value < 0;
    final digits = value.abs().round().toString();
    final buffer = StringBuffer();
    for (var i = 0; i < digits.length; i++) {
      if (i > 0 && (digits.length - i) % 3 == 0) buffer.write('.');
      buffer.write(digits[i]);
    }
    return '${negative ? '-' : ''}$buffer';
  }

  /// 3420 -> "3.420 h"
  static String hours(num value) => '${number(value)} h';

  /// 18.4 -> "18,4%"
  static String percent(num value, {int decimals = 0}) {
    final fixed = value.toStringAsFixed(decimals).replaceAll('.', ',');
    return '$fixed%';
  }

  /// 24.1 -> "▲ 24,1%" / -8.2 -> "▼ 8,2%"
  static String delta(num value, {String suffix = '%', int decimals = 1}) {
    final arrow = value >= 0 ? '▲' : '▼';
    final text = value.abs().toStringAsFixed(decimals).replaceAll('.', ',');
    return '$arrow $text$suffix';
  }

  static String two(int n) => n.toString().padLeft(2, '0');

  /// "2026-12-20" ou ISO completo -> "20/12"
  static String dayMonth(String? iso) {
    final d = DateTime.tryParse(iso ?? '');
    if (d == null) return '—';
    final l = d.isUtc && iso!.contains('T') ? d.toLocal() : d;
    return '${two(l.day)}/${two(l.month)}';
  }

  /// "2026-12-20" -> "20/12/2026"
  static String date(String? iso) {
    final d = DateTime.tryParse(iso ?? '');
    if (d == null) return '—';
    final l = d.isUtc && iso!.contains('T') ? d.toLocal() : d;
    return '${two(l.day)}/${two(l.month)}/${l.year}';
  }

  static String dateTime(String? iso) {
    final d = DateTime.tryParse(iso ?? '');
    if (d == null) return '—';
    final l = d.toLocal();
    return '${two(l.day)}/${two(l.month)}/${l.year} ${two(l.hour)}:${two(l.minute)}';
  }

  /// "há 2 h", "há 3 dias", "agora".
  static String ago(String? iso, {DateTime? now}) {
    final t = DateTime.tryParse(iso ?? '');
    if (t == null) return 'nunca';
    final diff = (now ?? DateTime.now()).toUtc().difference(t.toUtc());
    if (diff.inMinutes < 1) return 'agora';
    if (diff.inMinutes < 60) return 'há ${diff.inMinutes} min';
    if (diff.inHours < 24) return 'há ${diff.inHours} h';
    final days = diff.inDays;
    return days == 1 ? 'há 1 dia' : 'há $days dias';
  }

  /// Dias até o prazo: "em 12 dias", "hoje", "7 dias de atraso".
  static String dueIn(int days) {
    if (days == 0) return 'vence hoje';
    if (days > 0) return days == 1 ? 'em 1 dia' : 'em $days dias';
    final late = -days;
    return late == 1 ? '1 dia de atraso' : '$late dias de atraso';
  }

  /// Lê um prazo ISO e devolve a data local sem hora.
  static DateTime? parseDate(String? iso) {
    final d = DateTime.tryParse(iso ?? '');
    if (d == null) return null;
    return DateTime(d.year, d.month, d.day);
  }

  /// "yyyy-MM-dd" para enviar à API.
  static String isoDate(DateTime d) => '${d.year}-${two(d.month)}-${two(d.day)}';

  static const List<String> weekdays = ['seg', 'ter', 'qua', 'qui', 'sex', 'sáb', 'dom'];
}
