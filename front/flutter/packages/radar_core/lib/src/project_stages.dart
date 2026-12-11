import 'business_days.dart';

/// Uma das 12 etapas fixas de um projeto.
class ProjectStageDef {
  const ProjectStageDef({
    required this.number,
    required this.name,
    required this.owner,
    required this.defaultHours,
    this.teamStage = false,
  });

  final int number;
  final String name;

  /// Quem responde pela etapa (PO, Equipe, Setor, Diretoria).
  final String owner;
  final int defaultHours;

  /// Etapas feitas pela equipe de desenvolvimento: o prazo depende do
  /// tamanho da equipe.
  final bool teamStage;
}

abstract final class ProjectStages {
  static const List<ProjectStageDef> all = [
    ProjectStageDef(
        number: 1, name: 'Levantamento', owner: 'PO', defaultHours: 24),
    ProjectStageDef(number: 2, name: 'Protótipo', owner: 'PO', defaultHours: 16),
    ProjectStageDef(
        number: 3, name: 'Planejamento', owner: 'PO', defaultHours: 16),
    ProjectStageDef(number: 4, name: 'Backlog', owner: 'PO', defaultHours: 8),
    ProjectStageDef(
      number: 5,
      name: 'Desenvolvimento',
      owner: 'Equipe',
      defaultHours: 240,
      teamStage: true,
    ),
    ProjectStageDef(
      number: 6,
      name: 'Testes',
      owner: 'Equipe',
      defaultHours: 60,
      teamStage: true,
    ),
    ProjectStageDef(
        number: 7,
        name: 'Aprovação do setor',
        owner: 'Setor',
        defaultHours: 8),
    ProjectStageDef(
        number: 8, name: 'Homologação', owner: 'Setor', defaultHours: 24),
    ProjectStageDef(
        number: 9, name: 'Treinamento', owner: 'PO', defaultHours: 8),
    ProjectStageDef(
        number: 10,
        name: 'Aprovação final',
        owner: 'Diretoria',
        defaultHours: 4),
    ProjectStageDef(
      number: 11,
      name: 'Produção',
      owner: 'Equipe',
      defaultHours: 4,
      teamStage: true,
    ),
    ProjectStageDef(number: 12, name: 'Pós-entrega', owner: 'PO', defaultHours: 0),
  ];

  static int get count => all.length;

  static List<int> get defaultHours => [for (final s in all) s.defaultHours];

  static int totalHours(List<int> hours) => hours.fold(0, (a, b) => a + b);
}

/// Datas calculadas para uma etapa.
class StageSchedule {
  const StageSchedule({
    required this.number,
    required this.start,
    required this.end,
    required this.hours,
  });

  final int number;
  final DateTime start;
  final DateTime end;
  final int hours;
}

/// Calcula as datas das 12 etapas pela capacidade da equipe.
abstract final class ProjectScheduler {
  /// Um dia útil de uma pessoa rende 8 horas.
  static const int hoursPerDay = 8;

  /// Em etapas da equipe, cada dev rende 40% do dia em média (reuniões,
  /// revisões, trocas de contexto). Em décimos para evitar erro de ponto
  /// flutuante.
  static const int teamFocusTenths = 4;

  /// [hours] tem uma entrada por etapa (12). [devs] é o tamanho da equipe de
  /// desenvolvimento (mínimo 1).
  static List<StageSchedule> plan({
    required DateTime start,
    required List<int> hours,
    required int devs,
  }) {
    assert(hours.length == ProjectStages.count);
    final team = devs < 1 ? 1 : devs;
    final result = <StageSchedule>[];
    var cursor = BusinessDays.roll(start);

    for (var i = 0; i < ProjectStages.count; i++) {
      final def = ProjectStages.all[i];
      final h = hours[i];
      final days = _days(h, def.teamStage, team);
      final end = BusinessDays.add(cursor, days - 1);
      result.add(
        StageSchedule(number: def.number, start: cursor, end: end, hours: h),
      );
      cursor = BusinessDays.add(cursor, days);
    }
    return result;
  }

  static int _days(int hours, bool teamStage, int devs) {
    if (hours <= 0) return 1;
    final capacityTenths = teamStage
        ? hoursPerDay * devs * teamFocusTenths
        : hoursPerDay * 10;
    final needTenths = hours * 10;
    return (needTenths + capacityTenths - 1) ~/ capacityTenths;
  }

  /// Data de entrega prevista (início da última etapa).
  static DateTime deliveryDate(List<StageSchedule> plan) => plan.last.start;
}
