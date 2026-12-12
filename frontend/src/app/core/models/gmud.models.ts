export const STATUS_PROJETO_VALUES = [
  'PLANEJADO',
  'EM_ANDAMENTO',
  'PAUSADO',
  'CONCLUIDO',
  'CANCELADO',
] as const;
export type StatusProjeto = (typeof STATUS_PROJETO_VALUES)[number];

export const PRIORIDADE_PROJETO_VALUES = ['BAIXA', 'MEDIA', 'ALTA', 'CRITICA'] as const;
export type PrioridadeProjeto = (typeof PRIORIDADE_PROJETO_VALUES)[number];

export const STATUS_TAREFA_VALUES = [
  'BACKLOG',
  'A_FAZER',
  'EM_ANDAMENTO',
  'EM_REVISAO',
  'BLOQUEADA',
  'CONCLUIDA',
  'CANCELADA',
] as const;
export type StatusTarefa = (typeof STATUS_TAREFA_VALUES)[number];

export const TIPO_TAREFA_VALUES = [
  'TASK',
  'STORY',
  'BUG',
  'FEATURE',
  'SPIKE',
  'SUBTASK',
  'MELHORIA',
  'CHAMADO',
  'SUPORTE',
] as const;
export type TipoTarefa = (typeof TIPO_TAREFA_VALUES)[number];

export const PRIORIDADE_TAREFA_VALUES = ['BAIXA', 'MEDIA', 'ALTA', 'CRITICA'] as const;
export type PrioridadeTarefa = (typeof PRIORIDADE_TAREFA_VALUES)[number];

export const SEVERIDADE_RISCO_VALUES = ['BAIXA', 'MEDIA', 'ALTA', 'CRITICA'] as const;
export type SeveridadeRisco = (typeof SEVERIDADE_RISCO_VALUES)[number];

export const STATUS_RISCO_VALUES = ['ABERTO', 'MITIGANDO', 'RESOLVIDO', 'ACEITO'] as const;
export type StatusRisco = (typeof STATUS_RISCO_VALUES)[number];

export const STATUS_SOBREPOSICAO_VALUES = [
  'DETECTADA',
  'EM_ANALISE',
  'CONSOLIDADA',
  'DESCARTADA',
] as const;
export type StatusSobreposicao = (typeof STATUS_SOBREPOSICAO_VALUES)[number];

export const STATUS_TIMESHEET_VALUES = ['DRAFT', 'SUBMITTED', 'APPROVED', 'REJECTED'] as const;
export type StatusTimesheet = (typeof STATUS_TIMESHEET_VALUES)[number];

export const ATIVIDADE_TIMESHEET_VALUES = [
  'DEVELOPMENT',
  'MEETING',
  'CODE_REVIEW',
  'TESTING',
  'SUPPORT',
  'RESEARCH',
  'PLANNING',
  'TRAINING',
  'OTHER',
] as const;
export type AtividadeTimesheet = (typeof ATIVIDADE_TIMESHEET_VALUES)[number];

export const TIPO_JORNADA_VALUES = ['NORMAL', 'HORA_EXTRA', 'PLANTAO'] as const;
export type TipoJornada = (typeof TIPO_JORNADA_VALUES)[number];

export const STATUS_TIMESHEET_ITEM_VALUES = ['PENDING', 'APPROVED', 'REJECTED', 'PAID'] as const;
export type StatusTimesheetItem = (typeof STATUS_TIMESHEET_ITEM_VALUES)[number];

export const MODELO_COBRANCA_VALUES = ['TIME_MATERIAL', 'FIXED_PRICE', 'DEDICATED_TEAM'] as const;
export type ModeloCobranca = (typeof MODELO_COBRANCA_VALUES)[number];

export interface UnidadeNegocio {
  id: string;
  codigo: string;
  nome: string;
  cidadeUf: string | null;
  centroCustoPadrao: string | null;
  descricao: string | null;
  ativo: boolean;
  criadoEm: string;
  atualizadoEm: string;
}

export interface UnidadeNegocioRequest {
  codigo: string;
  nome: string;
  cidadeUf: string | null;
  centroCustoPadrao: string | null;
  descricao: string | null;
  ativo: boolean;
}

export interface UserUnidadeNegocio {
  userId: string;
  unidadeNegocioId: string;
  gestorUnidade: boolean;
}

export interface AppUser {
  id: string;
  username: string;
  email: string;
  fullName: string;
  cargoFuncao: string | null;
  gestorId: string | null;
  capacidadeSemanalHoras: number | null;
  taxaHoraPadrao: number | null;
  enabled: boolean;
  mfaEnabled: boolean;
  criadoEm: string;
  atualizadoEm: string;
  roles: string[];
  permissoes: string[];
}

export interface AppUserRequest {
  username: string;
  email: string;
  password: string | null;
  fullName: string;
  cargoFuncao: string | null;
  gestorId: string | null;
  capacidadeSemanalHoras: number | null;
  taxaHoraPadrao: number | null;
  enabled: boolean;
  mfaEnabled: boolean;
  roleIds: string[];
}

export interface Role {
  id: string;
  roleName: string;
  description: string | null;
  enabled: boolean;
}

export interface Permissao {
  id: string;
  codigo: string;
  descricao: string | null;
  enabled: boolean;
}

export interface Equipe {
  id: string;
  unidadeNegocioId: string;
  codigo: string;
  nome: string;
  descricao: string | null;
  ativo: boolean;
  criadoEm: string;
  atualizadoEm: string;
}

export interface EquipeRequest {
  unidadeNegocioId: string;
  codigo: string;
  nome: string;
  descricao: string | null;
  ativo: boolean;
}

export interface Cliente {
  id: string;
  codigo: string;
  nome: string;
  segmento: string | null;
  documento: string | null;
  responsavelContaId: string | null;
  ativo: boolean;
  criadoEm: string;
}

export interface Contrato {
  id: string;
  clienteId: string;
  codigo: string;
  nome: string;
  centroCusto: string | null;
  modeloCobranca: ModeloCobranca;
  dataInicio: string;
  dataFim: string | null;
  horasContratadas: number | null;
  valorHora: number | null;
  valorTotalOrcado: number | null;
  moeda: string | null;
  ativo: boolean;
  criadoEm: string;
}

export interface Projeto {
  id: string;
  unidadeNegocioId: string;
  equipeId: string | null;
  clienteId: string | null;
  contratoId: string | null;
  gestorId: string | null;
  codigo: string;
  centroCusto: string | null;
  nome: string;
  objetivoEstrategico: string | null;
  descricao: string | null;
  status: StatusProjeto | string;
  prioridade: PrioridadeProjeto | string;
  alinhamentoEstrategicoPct: number | null;
  percentualConclusao: number | null;
  orcamentoPrevisto: number | null;
  margemPrevistaPct: number | null;
  emRisco: boolean;
  dataInicio: string | null;
  dataPrevisao: string | null;
  dataConclusao: string | null;
  ativo: boolean;
  criadoEm: string;
  atualizadoEm: string;
}

export interface ProjetoRequest {
  unidadeNegocioId: string;
  equipeId: string | null;
  clienteId: string | null;
  contratoId: string | null;
  gestorId: string | null;
  codigo: string;
  centroCusto: string | null;
  nome: string;
  objetivoEstrategico: string | null;
  descricao: string | null;
  status: string;
  prioridade: string;
  alinhamentoEstrategicoPct: number | null;
  percentualConclusao: number | null;
  orcamentoPrevisto: number | null;
  margemPrevistaPct: number | null;
  emRisco: boolean;
  dataInicio: string | null;
  dataPrevisao: string | null;
  dataConclusao: string | null;
  ativo: boolean;
}

export interface Tarefa {
  id: string;
  projetoId: string;
  epicoId: string | null;
  sprintId: string | null;
  integracaoId: string | null;
  tarefaPredecessoraId: string | null;
  codigo: string;
  wbs: string | null;
  identificadorExterno: string | null;
  titulo: string;
  descricao: string | null;
  resumoIa: string | null;
  status: StatusTarefa | string;
  tipo: TipoTarefa | string;
  prioridade: PrioridadeTarefa | string;
  storyPoints: number | null;
  estimativaMinutos: number | null;
  duracaoDiasUteis: number | null;
  dataInicio: string | null;
  dataPrevisao: string | null;
  dataConclusao: string | null;
  percentualConclusao: number;
  bloqueada: boolean;
  motivoBloqueio: string | null;
  criadoEm: string;
  atualizadoEm: string;
}

export interface TarefaRequest {
  projetoId: string;
  epicoId: string | null;
  sprintId: string | null;
  integracaoId: string | null;
  tarefaPredecessoraId: string | null;
  codigo: string;
  wbs: string | null;
  identificadorExterno: string | null;
  titulo: string;
  descricao: string | null;
  resumoIa: string | null;
  status: string;
  tipo: string;
  prioridade: string;
  storyPoints: number | null;
  estimativaMinutos: number | null;
  duracaoDiasUteis: number | null;
  dataInicio: string | null;
  dataPrevisao: string | null;
  dataConclusao: string | null;
  percentualConclusao: number;
  bloqueada: boolean;
  motivoBloqueio: string | null;
}

export interface Timesheet {
  id: string;
  userId: string;
  periodoInicio: string;
  periodoFim: string;
  status: StatusTimesheet | string;
  submetidoEm: string | null;
  aprovadoPor: string | null;
  aprovadoEm: string | null;
  observacaoAprovacao: string | null;
  criadoEm: string;
  atualizadoEm: string;
}

export interface TimesheetItem {
  id: string;
  timesheetId: string;
  tarefaId: string | null;
  projetoId: string | null;
  contratoId: string | null;
  alocacaoId: string | null;
  unidadeNegocioId: string;
  timerSessaoId: string | null;
  dataTrabalho: string;
  horaInicio: string | null;
  horaFim: string | null;
  pausaMinutos: number;
  atividade: AtividadeTimesheet | string;
  tipoJornada: TipoJornada | string;
  status: StatusTimesheetItem | string;
  descricao: string;
  observacoes: string | null;
  minutosTrabalhados: number;
  minutosNormais: number;
  minutosExtras: number;
  faturavel: boolean;
  pago: boolean;
  aprovado: boolean;
  aprovadoPor: string | null;
  aprovadoEm: string | null;
  taxaHoraAplicada: number | null;
  valorBillable: number | null;
  criadoEm: string;
}

export interface TimesheetItemRequest {
  timesheetId: string;
  tarefaId: string | null;
  projetoId: string | null;
  contratoId: string | null;
  alocacaoId: string | null;
  unidadeNegocioId: string;
  timerSessaoId: string | null;
  dataTrabalho: string;
  horaInicio: string | null;
  horaFim: string | null;
  pausaMinutos: number;
  atividade: string;
  tipoJornada: string;
  status: string;
  descricao: string;
  observacoes: string | null;
  minutosTrabalhados: number;
  minutosNormais: number;
  minutosExtras: number;
  faturavel: boolean;
  pago: boolean;
  aprovado: boolean;
  aprovadoPor: string | null;
  aprovadoEm: string | null;
  taxaHoraAplicada: number | null;
}

export interface RiscoProjeto {
  id: string;
  projetoId: string;
  titulo: string;
  impacto: string;
  causaRaiz: string;
  descricaoCausa: string | null;
  acaoSugerida: string;
  severidade: SeveridadeRisco | string;
  diasParado: number;
  status: StatusRisco | string;
  identificadoEm: string;
  resolvidoEm: string | null;
}

export interface RiscoProjetoRequest {
  projetoId: string;
  titulo: string;
  impacto: string;
  causaRaiz: string;
  descricaoCausa: string | null;
  acaoSugerida: string;
  severidade: string;
  diasParado: number;
  status: string;
  resolvidoEm: string | null;
}

export interface SobreposicaoEscopo {
  id: string;
  projetoOrigemId: string;
  projetoDestinoId: string;
  similaridadePct: number;
  entregaveisCompartilhados: number;
  horasEconomizadasEstimadas: number | null;
  analiseIa: string;
  status: StatusSobreposicao | string;
  detectadoEm: string;
}

export interface SobreposicaoEscopoRequest {
  projetoOrigemId: string;
  projetoDestinoId: string;
  similaridadePct: number;
  entregaveisCompartilhados: number;
  horasEconomizadasEstimadas: number | null;
  analiseIa: string;
  status: string;
}

export interface DecisaoExecutiva {
  id: string;
  unidadeNegocioId: string | null;
  projetoId: string | null;
  sobreposicaoId: string | null;
  riscoId: string | null;
  decididoPor: string;
  tipoDecisao: string;
  titulo: string;
  justificativa: string | null;
  unidadesNotificadas: boolean;
  decididoEm: string;
}

export interface AuditLog {
  id: string;
  actorUsername: string | null;
  httpMethod: string;
  requestPath: string;
  responseStatus: number;
  createdAt: string;
}

export interface MfaChallenge {
  id: string;
  userId: string;
  challengeType: string;
  expiresAt: string;
  failedAttempts: number;
  createdAt: string;
}
