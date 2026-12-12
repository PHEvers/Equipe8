export interface ResourceDefinition { key: string; path: string; label: string; section: string; icon: string; }

const RELATION_RESOURCES: Record<string, string> = {
  responsavelContaId: 'usuarios', gestorId: 'usuarios', userId: 'usuarios', usuarioId: 'usuarios', usuarioResponsavelId: 'usuarios', decididoPor: 'usuarios', aprovadoPor: 'usuarios', enviadoPor: 'usuarios', roleIds: 'roles', roleId: 'roles', permissaoId: 'permissoes',
  unidadeNegocioId: 'unidades-negocio', unidadeId: 'unidades-negocio', equipeId: 'equipes', clienteId: 'clientes', contratoId: 'contratos', projetoId: 'projetos', projetoOrigemId: 'projetos', projetoDestinoId: 'projetos',
  tarefaId: 'tarefas', tarefaPredecessoraId: 'tarefas', epicoId: 'epicos', sprintId: 'sprints', integracaoId: 'integracoes', alocacaoId: 'alocacoes-profissionais', timesheetId: 'timesheets', timesheetItemId: 'timesheet-itens', timerSessaoId: 'timer-sessoes',
  boardId: 'kanban-boards', colunaId: 'kanban-colunas', colunaOrigemId: 'kanban-colunas', colunaDestinoId: 'kanban-colunas', cardId: 'kanban-cards', kanbanCardId: 'kanban-cards', labelId: 'kanban-card-labels', sobreposicaoId: 'sobreposicoes-escopo', riscoId: 'riscos',
};

export function relationResourceFor(fieldName: string): string | undefined { return RELATION_RESOURCES[fieldName]; }

const rows: Array<[string, string, string, string]> = [
  ['clientes','clientes','Clientes','bi-buildings'],['contratos','contratos','Contratos','bi-file-earmark-text'],
  ['projetos','projetos','Projetos','bi-kanban'],['riscos','riscos','Riscos de projetos','bi-exclamation-triangle'],
  ['sobreposicoes-escopo','sobreposicoes-escopo','Sobreposições de escopo','bi-intersect'],['decisoes-executivas','decisoes-executivas','Decisões executivas','bi-check2-square'],
  ['tarefas','tarefas','Tarefas','bi-list-task'],['epicos','epicos','Épicos','bi-layers'],['sprints','sprints','Sprints','bi-calendar3'],
  ['tarefa-responsaveis','tarefa-responsaveis','Responsáveis das tarefas','bi-person-check'],
  ['kanban-boards','kanban-boards','Quadros Kanban','bi-kanban-fill'],['kanban-colunas','kanban-colunas','Colunas Kanban','bi-columns-gap'],
  ['kanban-cards','kanban-cards','Cartões Kanban','bi-card-text'],['kanban-card-labels','kanban-card-labels','Etiquetas Kanban','bi-tags'],
  ['kanban-card-comentarios','kanban-card-comentarios','Comentários dos cartões','bi-chat-left-text'],['kanban-card-historicos','kanban-card-historicos','Histórico dos cartões','bi-clock-history'],
  ['kanban-card-label-rels','kanban-card-label-rels','Etiquetas dos cartões','bi-bookmark-check'],
  ['equipes','equipes','Equipes','bi-people'],['equipe-membros','equipe-membros','Membros das equipes','bi-person-plus'],
  ['alocacoes-profissionais','alocacoes-profissionais','Alocações profissionais','bi-person-workspace'],
  ['timesheets','timesheets','Folhas de horas','bi-calendar-week'],['timesheet-itens','timesheet-itens','Lançamentos de horas','bi-stopwatch'],
  ['timer-sessoes','timer-sessoes','Sessões do cronômetro','bi-play-circle'],['timer-pausas','timer-pausas','Pausas do cronômetro','bi-pause-circle'],
  ['usuarios','usuarios','Usuários','bi-person-badge'],['roles','roles','Papéis de acesso','bi-shield-check'],['permissoes','permissoes','Permissões','bi-key'],['role-permissoes','role-permissoes','Permissões dos papéis','bi-shield-plus'],
  ['user-roles','user-roles','Papéis dos usuários','bi-person-gear'],['user-unidades-negocio','user-unidades-negocio','Unidades dos usuários','bi-building-gear'],
  ['unidades-negocio','unidades-negocio','Unidades de negócio','bi-buildings'],['auditoria','auditoria','Auditoria','bi-journal-text'],
  ['integracoes','integracoes','Integrações','bi-plug'],['registros-externos','registros-externos','Registros externos','bi-box-arrow-up-right'],
  ['sincronizacoes','sincronizacoes','Sincronizações','bi-arrow-repeat'],['anexos','anexos','Anexos','bi-paperclip'],
  ['mfa-challenges','mfa-challenges','Desafios MFA','bi-shield-lock'],
];

export const RESOURCE_DEFINITIONS: ResourceDefinition[] = rows.map(([key, path, label, icon]) => ({
  key, path: `/api/v1/${path}`, label,
  section: ['clientes','contratos','projetos','riscos','sobreposicoes-escopo','decisoes-executivas'].includes(key) ? 'Portfólio' :
    ['tarefas','tarefa-responsaveis','epicos','sprints','kanban-boards','kanban-colunas','kanban-cards','kanban-card-labels','kanban-card-label-rels','kanban-card-comentarios','kanban-card-historicos'].includes(key) ? 'Execução' :
    ['equipes','equipe-membros','alocacoes-profissionais','timesheets','timesheet-itens','timer-sessoes','timer-pausas'].includes(key) ? 'Equipes e horas' : 'Administração',
  icon,
}));

export function resourceByKey(key: string | null): ResourceDefinition | undefined {
  return RESOURCE_DEFINITIONS.find((resource) => resource.key === key);
}
