import { ATIVIDADE_TIMESHEET_VALUES, PRIORIDADE_PROJETO_VALUES, STATUS_PROJETO_VALUES, STATUS_TAREFA_VALUES, TIPO_TAREFA_VALUES } from './gmud.models';

describe('GMUD model values', () => {
  it('exports domain status and classification sets used by forms', () => {
    expect(STATUS_PROJETO_VALUES).toContain('EM_ANDAMENTO');
    expect(PRIORIDADE_PROJETO_VALUES).toContain('CRITICA');
    expect(STATUS_TAREFA_VALUES).toContain('CONCLUIDA');
    expect(TIPO_TAREFA_VALUES).toContain('BUG');
    expect(ATIVIDADE_TIMESHEET_VALUES).toContain('DEVELOPMENT');
  });
});
