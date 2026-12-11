/// Cálculo de dias úteis (sábado e domingo ficam de fora; feriados não são
/// considerados).
abstract final class BusinessDays {
  static DateTime dateOnly(DateTime d) => DateTime(d.year, d.month, d.day);

  static bool isBusinessDay(DateTime d) =>
      d.weekday != DateTime.saturday && d.weekday != DateTime.sunday;

  /// Primeiro dia útil em ou depois de [d].
  static DateTime roll(DateTime d) {
    var day = dateOnly(d);
    while (!isBusinessDay(day)) {
      day = day.add(const Duration(days: 1));
    }
    return day;
  }

  /// Soma [days] dias úteis a [d] (que deve ser um dia útil).
  static DateTime add(DateTime d, int days) {
    var day = roll(d);
    var left = days;
    while (left > 0) {
      day = DateTime(day.year, day.month, day.day + 1);
      if (isBusinessDay(day)) left--;
    }
    return day;
  }
}
