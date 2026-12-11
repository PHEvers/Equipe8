import 'user_role.dart';

/// Telas e ações controladas por perfil (tela "Perfis e permissões").
enum Feature {
  dashboard('Painel e indicadores', 'Visão consolidada'),
  initiatives('Iniciativas e detalhe', 'Lista e linha do tempo'),
  overlaps('Sobreposições', 'Comparar e decidir'),
  risks('Riscos e atrasos', 'Causa e ação'),
  projectRegistry('Projetos · cadastro', 'Criar e editar'),
  projectAcceptance('Projetos · aceite de etapa', 'Aprovar avanço'),
  priorityRequests('Pedido de prioridade', 'Aprovar ou recusar'),
  projectTasks('Tarefas do projeto', 'Quadro da sprint'),
  myDeliveries('Minhas entregas', 'Revisar resumo da IA'),
  sources('Fontes de dados', 'Conectar e mapear'),
  goals('Objetivos estratégicos', 'Definir e medir'),
  people('Pessoas e acessos', 'Convidar e mudar perfil');

  const Feature(this.label, this.description);

  final String label;
  final String description;
}

/// Alcance de um perfil sobre uma [Feature].
enum Access {
  none('—'),
  full('Acesso total'),
  scoped('Só as suas'),
  ownProjects('Seus projetos'),
  readOnly('Só leitura'),
  request('Pedir');

  const Access(this.label);

  final String label;

  /// Pode abrir a tela e ver dados.
  bool get canRead =>
      this == full || this == scoped || this == ownProjects || this == readOnly;

  /// Pode criar ou alterar (dentro do alcance).
  bool get canWrite => this == full || this == scoped || this == ownProjects;

  /// Pode apenas pedir (sem aprovar).
  bool get canRequest => this == request;
}

/// Matriz de permissões. Única fonte de verdade: a API usa para negar acesso
/// e o app usa para esconder telas e desenhar a tela de permissões.
abstract final class Permissions {
  // Ordem das colunas = ordem de [UserRole.values]:
  // diretoria, gestão, PO, desenvolvedor.
  static const Map<Feature, List<Access>> _matrix = {
    Feature.dashboard: [
      Access.full,
      Access.scoped,
      Access.ownProjects,
      Access.none,
    ],
    Feature.initiatives: [
      Access.full,
      Access.scoped,
      Access.ownProjects,
      Access.readOnly,
    ],
    Feature.overlaps: [
      Access.full,
      Access.readOnly,
      Access.readOnly,
      Access.none,
    ],
    Feature.risks: [
      Access.full,
      Access.scoped,
      Access.ownProjects,
      Access.none,
    ],
    Feature.projectRegistry: [
      Access.full,
      Access.scoped,
      Access.full,
      Access.none,
    ],
    Feature.projectAcceptance: [
      Access.none,
      Access.none,
      Access.full,
      Access.none,
    ],
    Feature.priorityRequests: [
      Access.full,
      Access.scoped,
      Access.request,
      Access.none,
    ],
    Feature.projectTasks: [
      Access.readOnly,
      Access.readOnly,
      Access.full,
      Access.full,
    ],
    Feature.myDeliveries: [
      Access.none,
      Access.none,
      Access.none,
      Access.full,
    ],
    Feature.sources: [
      Access.full,
      Access.scoped,
      Access.ownProjects,
      Access.none,
    ],
    Feature.goals: [
      Access.full,
      Access.readOnly,
      Access.readOnly,
      Access.none,
    ],
    Feature.people: [
      Access.full,
      Access.scoped,
      Access.none,
      Access.none,
    ],
  };

  static Access of(UserRole role, Feature feature) =>
      _matrix[feature]![role.index];

  static bool canRead(UserRole role, Feature feature) =>
      of(role, feature).canRead;

  static bool canWrite(UserRole role, Feature feature) =>
      of(role, feature).canWrite;

  /// Linhas da tela de permissões, na ordem de exibição.
  static List<Feature> get rows => Feature.values;

  /// Perfis que enxergam todas as unidades.
  static bool seesAllUnits(UserRole role) => role == UserRole.diretoria;
}
