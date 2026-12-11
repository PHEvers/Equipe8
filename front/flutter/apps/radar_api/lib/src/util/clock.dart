/// Relógio injetável (os testes trocam por um relógio fixo).
class Clock {
  const Clock();

  DateTime now() => DateTime.now().toUtc();
}

class FixedClock extends Clock {
  FixedClock(this.value);

  DateTime value;

  @override
  DateTime now() => value;
}

String isoUtc(DateTime d) => d.toUtc().toIso8601String();

DateTime? parseIso(Object? v) => v is String ? DateTime.tryParse(v)?.toUtc() : null;

/// Início do dia (UTC) da data informada.
DateTime dayStart(DateTime d) => DateTime.utc(d.year, d.month, d.day);

/// Semana ISO (1–53).
int isoWeek(DateTime date) {
  final d = DateTime.utc(date.year, date.month, date.day);
  final thursday = d.add(Duration(days: 4 - (d.weekday)));
  final firstJan = DateTime.utc(thursday.year, 1, 1);
  return ((thursday.difference(firstJan).inDays) / 7).floor() + 1;
}
