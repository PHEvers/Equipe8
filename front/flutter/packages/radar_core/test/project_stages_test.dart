import 'package:radar_core/radar_core.dart';
import 'package:test/test.dart';

String _d(DateTime d) =>
    '${d.year}-${d.month.toString().padLeft(2, '0')}-${d.day.toString().padLeft(2, '0')}';

void main() {
  group('ProjectStages', () {
    test('são 12 etapas fixas, numeradas de 1 a 12', () {
      expect(ProjectStages.count, 12);
      expect([for (final s in ProjectStages.all) s.number],
          [for (var i = 1; i <= 12; i++) i]);
    });

    test('horas padrão somam 412 h', () {
      expect(ProjectStages.totalHours(ProjectStages.defaultHours), 412);
    });
  });

  group('BusinessDays', () {
    test('roll pula fim de semana', () {
      expect(_d(BusinessDays.roll(DateTime(2026, 10, 10))), '2026-10-12');
      expect(_d(BusinessDays.roll(DateTime(2026, 10, 12))), '2026-10-12');
    });

    test('add soma dias úteis', () {
      expect(_d(BusinessDays.add(DateTime(2026, 10, 5), 5)), '2026-10-12');
      expect(_d(BusinessDays.add(DateTime(2026, 10, 5), 0)), '2026-10-05');
    });
  });

  group('ProjectScheduler', () {
    final plan = ProjectScheduler.plan(
      start: DateTime(2026, 10, 6),
      hours: ProjectStages.defaultHours,
      devs: 3,
    );

    test('calcula início e fim de cada etapa', () {
      final starts = [for (final s in plan) _d(s.start)];
      expect(starts.sublist(0, 6), [
        '2026-10-06',
        '2026-10-09',
        '2026-10-13',
        '2026-10-15',
        '2026-10-16',
        '2026-11-20',
      ]);
      expect(_d(plan[4].end), '2026-11-19');
      expect(_d(plan[5].end), '2026-11-30');
    });

    test('etapa sem horas ocupa um dia', () {
      expect(plan.last.start, plan.last.end);
    });

    test('equipe maior encurta etapas de desenvolvimento', () {
      final bigger = ProjectScheduler.plan(
        start: DateTime(2026, 10, 6),
        hours: ProjectStages.defaultHours,
        devs: 6,
      );
      expect(bigger[5].start.isBefore(plan[5].start), isTrue);
    });

    test('data de início em fim de semana vai para segunda', () {
      final p = ProjectScheduler.plan(
        start: DateTime(2026, 10, 10),
        hours: ProjectStages.defaultHours,
        devs: 1,
      );
      expect(_d(p.first.start), '2026-10-12');
    });
  });
}
