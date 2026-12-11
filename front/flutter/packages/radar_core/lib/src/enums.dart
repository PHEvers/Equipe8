/// Situação de uma iniciativa.
enum InitiativeStatus {
  noPrazo('no_prazo', 'No prazo'),
  atrasado('atrasado', 'Atrasado'),
  emRisco('em_risco', 'Em risco'),
  parado('parado', 'Parado'),
  sobreposicao('sobreposicao', 'Sobreposição'),
  concluida('concluida', 'Concluída');

  const InitiativeStatus(this.wire, this.label);

  final String wire;
  final String label;

  /// Precisa de atenção (aparece em "Riscos e atrasos").
  bool get isRisk => this == atrasado || this == emRisco || this == parado;

  bool get isDone => this == concluida;

  static InitiativeStatus parse(String? value) {
    for (final s in values) {
      if (s.wire == value) return s;
    }
    return InitiativeStatus.noPrazo;
  }
}

/// Ferramenta de onde o Radar lê o trabalho.
enum SourceTool {
  github('github', 'GitHub'),
  jira('jira', 'Jira'),
  sheet('sheet', 'Planilha');

  const SourceTool(this.wire, this.label);

  final String wire;
  final String label;

  static SourceTool parse(String? value) {
    for (final s in values) {
      if (s.wire == value) return s;
    }
    return SourceTool.github;
  }
}

enum ProjectStatus {
  noPrazo('no_prazo', 'No prazo'),
  emRisco('em_risco', 'Em risco'),
  atrasado('atrasado', 'Atrasado'),
  aguardandoAprovacao('aguardando_aprovacao', 'Aguardando aprovação'),
  concluido('concluido', 'Concluído'),
  fila('fila', 'Fila');

  const ProjectStatus(this.wire, this.label);

  final String wire;
  final String label;

  static ProjectStatus parse(String? value) {
    for (final s in values) {
      if (s.wire == value) return s;
    }
    return ProjectStatus.noPrazo;
  }
}

enum TaskStatus {
  todo('todo', 'A fazer'),
  doing('doing', 'Em andamento'),
  review('review', 'Em revisão'),
  done('done', 'Concluídas');

  const TaskStatus(this.wire, this.label);

  final String wire;
  final String label;

  static TaskStatus parse(String? value) {
    for (final s in values) {
      if (s.wire == value) return s;
    }
    return TaskStatus.todo;
  }
}

/// Estado de uma entrega na tela "Minhas entregas".
enum DeliveryState {
  pending('pending', 'Aguardando revisão'),
  editing('editing', 'Editando'),
  published('published', 'Publicado'),
  hidden('hidden', 'Oculto');

  const DeliveryState(this.wire, this.label);

  final String wire;
  final String label;

  static DeliveryState parse(String? value) {
    for (final s in values) {
      if (s.wire == value) return s;
    }
    return DeliveryState.pending;
  }
}

/// Decisão da diretoria sobre uma sobreposição.
enum OverlapDecision {
  unify('unify', 'Unificar'),
  keep('keep', 'Manter as duas'),
  pause('pause', 'Pausar uma');

  const OverlapDecision(this.wire, this.label);

  final String wire;
  final String label;

  static OverlapDecision? tryParse(String? value) {
    for (final s in values) {
      if (s.wire == value) return s;
    }
    return null;
  }
}
