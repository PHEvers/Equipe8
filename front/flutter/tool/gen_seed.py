#!/usr/bin/env python3
"""Gera apps/radar_api/lib/src/seed/seed_json.dart com os dados de demonstração.

Todos os tempos são RELATIVOS (horas/dias antes ou depois do momento do
primeiro start da API), então o painel parece sempre "vivo".

Rodar:  python3 tool/gen_seed.py
"""
import json
import sys
from pathlib import Path

OUT = Path(__file__).resolve().parent.parent / 'apps/radar_api/lib/src/seed/seed_json.dart'

# ----------------------------------------------------------------- unidades
U = {}


def unit(id, name, tool, address, reads, sync_h, weekly8, prev, prs, cycle, prev_cycle, events):
    U[id] = dict(id=id, name=name, tool=tool, address=address, reads=reads,
                 syncHoursAgo=sync_h, weekly=[0, 0] + weekly8, prevDeliveries=prev,
                 prsInReview=prs, cycleDays=cycle, prevCycleDays=prev_cycle,
                 eventsToday=events)


unit('fin', 'Financeiro', 'github', 'financeiro-cobranca', 'commits, PRs e merges', 2,
     [3, 4, 5, 4, 6, 5, 7, 8], 34, 6, 3.4, 4.2, 96)
unit('atend', 'Atendimento', 'jira', 'ATD · quadro Suporte', 'tickets e mudanças de status', 3,
     [3, 3, 4, 5, 5, 6, 4, 5], 31, 3, 2.9, 3.1, 84)
unit('vendas', 'Vendas', 'jira', 'VND · quadro Comercial', 'tickets e mudanças de status', 24,
     [2, 3, 3, 4, 3, 3, 3, 3], 26, 2, 4.8, 4.1, 48)
unit('mkt', 'Marketing', 'jira', 'MKT · quadro Campanhas', 'tickets e mudanças de status', 5,
     [1, 2, 2, 3, 3, 3, 2, 3], 18, 1, 2.5, 2.7, 40)
unit('pessoas', 'Pessoas', 'sheet', 'projetos-rh.xlsx', 'linhas alteradas', 48,
     [1, 2, 2, 2, 2, 3, 2, 2], 16, 0, 5.1, 5.0, 28)
unit('log', 'Logística', 'sheet', 'logistica-2026.xlsx', 'linhas alteradas', 288,
     [1, 1, 2, 1, 2, 2, 1, 2], 15, 0, 6.3, 5.2, 16)

# ----------------------------------------------------------------- objetivos
GOALS = [
    dict(id='g1', name='Eficiência operacional', color='#0AA5D3', planned=35,
         description='Reduzir 20% do trabalho manual nas áreas de apoio até jun/2027.'),
    dict(id='g2', name='Experiência do cliente', color='#5888E8', planned=30,
         description='Resolver 80% dos chamados no primeiro contato.'),
    dict(id='g3', name='Crescimento de receita', color='#18A0A0', planned=25,
         description='Aumentar 15% a receita recorrente em 2027.'),
    dict(id='g4', name='Conformidade legal', color='#A070E0', planned=10,
         description='Cumprir 100% das obrigações fiscais e trabalhistas no prazo.'),
]

# -------------------------------------------------------------- iniciativas
# id, nome, unidade, objetivo, status, progresso, entregas, horas, prazo(dias a partir de hoje), equipe, ultima entrega (h)
INI = []


def ini(id, name, unit_id, goal, status, prog, deliveries, hours, due, team, last_h, scope=None, risk=None):
    d = dict(id=id, name=name, unitId=unit_id, goalId=goal, status=status, progress=prog,
             deliveries=deliveries, hours=hours, dueDays=due, team=team, lastDeliveryHoursAgo=last_h,
             scope=scope or [])
    if risk:
        d['risk'] = risk
    INI.append(d)


ini('i01', 'Cobrança automática de clientes', 'fin', 'g1', 'sobreposicao', 78, 14, 420, 12, 'Recebíveis', 2,
    scope=['Geração de boleto', 'Envio de cobrança por e-mail', 'Cadastro de clientes', 'Baixa automática do pagamento'])
ini('i02', 'Conciliação bancária', 'fin', 'g1', 'no_prazo', 90, 11, 300, 7, 'Tesouraria', 24)
ini('i03', 'Portal de boletos para clientes', 'fin', 'g2', 'no_prazo', 55, 8, 160, 33, 'Recebíveis', 3)
ini('i04', 'Cadastro único de fornecedores', 'fin', 'g1', 'sobreposicao', 25, 4, 120, 52, 'Pagamentos', 120,
    scope=['Cadastro de fornecedores', 'Validação de CNPJ', 'Histórico de contratos'])
ini('i05', 'Relatório fiscal mensal', 'fin', 'g4', 'no_prazo', 70, 5, 120, 10, 'Tesouraria', 24)

ini('i06', 'Chat com respostas sugeridas', 'atend', 'g2', 'no_prazo', 85, 12, 310, 10, 'Suporte N1', 3)
ini('i07', 'Portal de autoatendimento', 'atend', 'g2', 'sobreposicao', 60, 9, 210, 43, 'Suporte N2', 6,
    scope=['Central de ajuda pesquisável', 'Abertura de chamado', 'Acompanhamento de protocolo'])
ini('i08', 'Base de conhecimento unificada', 'atend', 'g2', 'no_prazo', 72, 5, 90, 31, 'Suporte N2', 30)
ini('i09', 'Triagem automática de chamados', 'atend', 'g1', 'no_prazo', 58, 4, 110, 38, 'Suporte N1', 48)
ini('i10', 'Pesquisa de satisfação pós-atendimento', 'atend', 'g2', 'no_prazo', 66, 3, 60, 20, 'Suporte N1', 72)
ini('i11', 'Painel de SLA do suporte', 'atend', 'g1', 'no_prazo', 40, 2, 50, 58, 'Suporte N2', 96)

ini('i12', 'Integração com o CRM', 'vendas', 'g3', 'atrasado', 40, 6, 380, -7, 'Comercial', 18,
    risk=dict(cause='Aguardando acesso à API (TI)', sinceDays=7, impactDays=9, action='Cobrar a TI', reason='Aguardando outra área')) 
ini('i13', 'Metas por vendedor', 'vendas', 'g3', 'atrasado', 30, 4, 160, -10, 'Comercial', 40,
    risk=dict(cause='Fornecedor do ERP atrasou', sinceDays=10, impactDays=5, action='Renegociar prazo', reason='Dependência externa'))
ini('i14', 'Cobrança recorrente automática', 'vendas', 'g3', 'sobreposicao', 40, 6, 220, 54, 'Comercial', 30,
    scope=['Geração de boleto', 'Envio de cobrança por e-mail', 'Cadastro de clientes', 'Régua de lembretes'])
ini('i15', 'Ajustes no cadastro de produtos', 'vendas', None, 'no_prazo', 80, 8, 69, 4, 'Comercial', 26)

ini('i16', 'Disparo de campanhas por segmento', 'mkt', 'g3', 'concluida', 100, 8, 180, -3, 'Campanhas', 50)
ini('i17', 'Landing de eventos', 'mkt', 'g3', 'no_prazo', 45, 3, 60, 38, 'Campanhas', 60)
ini('i18', 'Portal de conteúdo de ajuda', 'mkt', 'g2', 'sobreposicao', 60, 8, 90, 22, 'Conteúdo', 12,
    scope=['Central de ajuda pesquisável', 'Abertura de chamado', 'Artigos por tema'])

ini('i19', 'Nova folha de ponto', 'pessoas', 'g4', 'em_risco', 50, 5, 98, 14, 'People Ops', 48,
    risk=dict(cause='Escopo mudou 2 vezes', sinceDays=4, impactDays=3, action='Congelar escopo', reason='Escopo mudou'))
ini('i20', 'Pesquisa de clima', 'pessoas', None, 'no_prazo', 65, 4, 102, 22, 'People Ops', 72)
ini('i21', 'Portal do colaborador', 'pessoas', 'g4', 'no_prazo', 35, 7, 90, 67, 'People Ops', 96)

ini('i22', 'App de inventário', 'log', 'g1', 'parado', 35, 3, 240, 2, 'Armazém', 288,
    risk=dict(cause='Sem atividade há 12 dias', sinceDays=12, impactDays=12, action='Falar com a gestora', reason='Falta de pessoa'))
ini('i23', 'Roteirização de entregas', 'log', 'g1', 'no_prazo', 20, 2, 120, 81, 'Frota', 120)
ini('i24', 'Cadastro de fornecedores de transporte', 'log', 'g1', 'sobreposicao', 55, 7, 100, 46, 'Frota', 96,
    scope=['Cadastro de fornecedores', 'Validação de CNPJ', 'Avaliação de desempenho'])

# ---------------------------------------------------------------- entregas
DEL = []


def dl(ini_id, h, title, commit, pr, files, add, dele, author, state='published', maint=False, ai=True):
    DEL.append(dict(initiativeId=ini_id, hoursAgo=h, title=title, commit=commit, pr=pr, files=files,
                    additions=add, deletions=dele, author=author, state=state, maintenance=maint, aiSuggested=ai))


# Financeiro (dev: rafael.dias)
dl('i01', 6, 'Cálculo automático de juros nos boletos ficou pronto.',
   'feat(boleto): adiciona cálculo de juros e multa por atraso', 128, 6, 214, 38, 'rafael.dias', 'pending')
dl('i01', 75, 'Envio do boleto por e-mail passou a usar o modelo novo.',
   'feat(email): novo template de envio de boleto', 124, 4, 96, 22, 'rafael.dias')
dl('i01', 114, 'Regras de vencimento por tipo de cliente foram configuradas.',
   'feat(regras): vencimento por segmento de cliente', 119, 9, 310, 41, 'camila.nunes')
dl('i01', 260, 'Testes automáticos da cobrança cobrem 82% do código.',
   'test: amplia cobertura do módulo de cobrança', 113, 11, 402, 15, 'rafael.dias')
dl('i03', 21, 'Tela de segunda via do boleto passou a mostrar o histórico de pagamentos.',
   'fix(segunda-via): corrige histórico de pagamentos vazio', 131, 2, 48, 12, 'rafael.dias', 'editing')
dl('i03', 100, 'Portal ganhou filtro por período nas faturas.',
   'feat(portal): filtro de período nas faturas', 122, 5, 120, 20, 'felipe.araujo')
dl('i02', 26, 'Conciliação passou nos testes de homologação com o banco.',
   'feat(conciliacao): valida retorno do banco no padrão CNAB', 124, 9, 280, 60, 'rafael.dias')
dl('i02', 52, 'Divergências de conciliação agora geram alerta para a tesouraria.',
   'feat(conciliacao): alerta de divergência', 120, 3, 90, 8, 'rafael.dias')
dl('i05', 33, 'Exportação do relatório fiscal em PDF foi corrigida.',
   'fix(relatorio): corrige exportação em PDF', 127, 2, 31, 14, 'camila.nunes')
dl('i04', 120, 'Levantamento de fornecedores duplicados concluído.',
   'docs: mapeia fornecedores duplicados', 109, 1, 40, 0, 'felipe.araujo')
dl('i01', 28, 'Dependências do projeto foram atualizadas.',
   'chore: atualiza dependências do projeto', 126, 3, 12, 12, 'rafael.dias', 'hidden', True, False)
dl('i02', 40, 'Ajustes internos de formatação.',
   'chore: lint e formatação', 121, 8, 25, 25, 'rafael.dias', 'hidden', True, False)
dl('i05', 50, 'Atualização de pacotes de segurança.',
   'chore(deps): atualiza pacotes de segurança', 123, 2, 6, 6, 'rafael.dias', 'hidden', True, False)
dl('i05', 70, 'Relatório fiscal agora lista notas canceladas separadamente.',
   'feat(relatorio): separa notas canceladas', 118, 5, 88, 10, 'rafael.dias', 'pending')
# Atendimento
dl('i06', 3, 'Chat passou a sugerir respostas a partir da base de conhecimento.',
   'ATD-212: sugestões de resposta no chat', 0, 0, 0, 0, 'julia.costa')
dl('i07', 6, 'Portal de autoatendimento entrou em homologação.',
   'ATD-230: ambiente de homologação do portal', 0, 0, 0, 0, 'julia.costa')
dl('i08', 30, 'Artigos da base ganharam busca por tema.',
   'ATD-241: busca por tema', 0, 0, 0, 0, 'andre.luz')
dl('i09', 48, 'Chamados novos já chegam classificados por assunto.',
   'ATD-250: classificação automática', 0, 0, 0, 0, 'julia.costa')
dl('i10', 72, 'Pesquisa de satisfação passa a ser enviada ao fechar o chamado.',
   'ATD-255: envio automático da pesquisa', 0, 0, 0, 0, 'andre.luz')
# Vendas
dl('i12', 18, 'Sincronização de contatos com o CRM entrou em teste.',
   'VND-90: sync de contatos', 0, 0, 0, 0, 'sofia.brito')
dl('i14', 30, 'Cadastro de assinaturas mensais por boleto foi criado.',
   'VND-101: assinaturas recorrentes', 0, 0, 0, 0, 'sofia.brito')
dl('i15', 26, 'Cadastro de produtos aceita variações de tamanho e cor.',
   'VND-87: variações de produto', 0, 0, 0, 0, 'diego.martins')
# Marketing
dl('i16', 50, 'Campanhas por segmento foram concluídas e publicadas.',
   'MKT-61: disparo por segmento', 0, 0, 0, 0, 'patricia.gomes')
dl('i18', 12, 'Portal de conteúdo ganhou artigos por tema.',
   'MKT-70: artigos por tema', 0, 0, 0, 0, 'patricia.gomes')
dl('i17', 60, 'Landing de eventos publicada em ambiente de teste.',
   'MKT-66: landing de eventos', 0, 0, 0, 0, 'patricia.gomes')
# Pessoas / Logística
dl('i20', 72, 'Pesquisa de clima passou para a fase de testes.',
   'linha 18 alterada: Pesquisa de clima → Testes', 0, 0, 0, 0, 'larissa.prado')
dl('i19', 48, 'Folha de ponto: regras de banco de horas revisadas.',
   'linha 7 alterada: Nova folha de ponto', 0, 0, 0, 0, 'larissa.prado')
dl('i22', 288, 'Inventário: última atualização antes da pausa.',
   'linha 4 alterada: App de inventário', 0, 0, 0, 0, 'diego.martins')
dl('i24', 96, 'Cadastro de transportadoras ganhou validação de CNPJ.',
   'linha 12 alterada: Fornecedores de transporte', 0, 0, 0, 0, 'diego.martins')

# -------------------------------------------------------------- sobreposições
OVER = [
    dict(id='o1', aId='i01', bId='i14', similarity=87, shared=3, total=4, status='open', savingsHours=160,
         sharedText='Mesmo cadastro de clientes e o mesmo envio de cobrança. Juntas, somam {hours} h de esforço.',
         explanation='As duas geram boletos automaticamente e enviam cobrança por e-mail para o mesmo cadastro de clientes.',
         leader='Financeiro', createdHoursAgo=1),
    dict(id='o2', aId='i07', bId='i18', similarity=72, shared=2, total=3, status='open', savingsHours=90,
         sharedText='Ambas entregam uma central de ajuda pesquisável e a abertura de chamados. Juntas, somam {hours} h de esforço.',
         explanation='As duas constroem uma central de ajuda pesquisável com abertura de chamado; o conteúdo pode ser compartilhado.',
         leader='Atendimento', createdHoursAgo=30),
    dict(id='o3', aId='i04', bId='i24', similarity=54, shared=2, total=3, status='tracking', savingsHours=0,
         sharedText='Ambas mantêm um cadastro de fornecedores com validação de CNPJ. Juntas, somam {hours} h de esforço.',
         explanation='Há cadastro e validação de CNPJ em comum, mas a avaliação de desempenho é só da logística.',
         leader='Financeiro', createdHoursAgo=96),
]

# ------------------------------------------------------------------ projetos
PROJ = []


def proj(id, name, unit_id, po, req, team, stage, status, orig, cur, spent, est, goal=None, started=60, gain='', init=None):
    PROJ.append(dict(id=id, name=name, unitId=unit_id, po=po, requester=req, team=team, stage=stage,
                     status=status, origDueDays=orig, curDueDays=cur, hoursSpent=spent, hoursEstimated=est,
                     goalId=goal, startedDaysAgo=started, expectedGain=gain, initiativeId=init))


proj('p01', 'Cobrança automática de clientes', 'fin', 'bruno.souza', 'carla.mendes',
     ['rafael.dias', 'camila.nunes', 'felipe.araujo'], 6, 'no_prazo', 12, 12, 420, 540, 'g1', 63,
     '−40% de tempo na cobrança manual', 'i01')
proj('p02', 'Integração com o CRM', 'vendas', 'thiago.rocha', 'paulo.reis', ['sofia.brito', 'diego.martins'],
     5, 'atrasado', -7, 11, 380, 300, 'g3', 70, 'Ofertas ligadas ao funil de vendas', 'i12')
proj('p03', 'Portal de autoatendimento', 'atend', 'julia.costa', 'fernanda.lopes', ['julia.costa', 'andre.luz'],
     4, 'no_prazo', 43, 43, 160, 620, 'g2', 35, 'Resolver 80% no primeiro contato', 'i07')
proj('p04', 'App de inventário', 'log', 'marcos.lima', 'carla.mendes', ['diego.martins', 'andre.luz'],
     5, 'em_risco', 2, 14, 240, 260, 'g1', 80, 'Inventário anual em 20/12', 'i22')
proj('p05', 'Nova folha de ponto', 'pessoas', 'renata.alves', 'fernanda.lopes', ['larissa.prado', 'patricia.gomes'],
     3, 'no_prazo', 14, 14, 90, 300, 'g4', 25, 'Conformidade com a nova regra de ponto', 'i19')
proj('p07', 'Portal de boletos para clientes', 'fin', 'bruno.souza', 'carla.mendes', ['rafael.dias', 'felipe.araujo'],
     4, 'no_prazo', 33, 33, 160, 420, 'g2', 30, 'Segunda via sem chamado ao suporte', 'i03')
proj('p08', 'Relatório fiscal mensal', 'fin', 'bruno.souza', 'carla.mendes', ['camila.nunes', 'rafael.dias'],
     7, 'no_prazo', 10, 10, 120, 160, 'g4', 75, 'Fechamento fiscal em 1 dia', 'i05')
proj('p09', 'Chat com respostas sugeridas', 'atend', 'julia.costa', 'fernanda.lopes', ['andre.luz', 'julia.costa'],
     11, 'no_prazo', 10, 10, 300, 320, 'g2', 90, 'Respostas 30% mais rápidas', 'i06')
proj('p10', 'Metas por vendedor', 'vendas', 'thiago.rocha', 'paulo.reis', ['sofia.brito'],
     2, 'atrasado', -10, 9, 40, 160, 'g3', 45, 'Metas visíveis por vendedor', 'i13')
proj('p11', 'Landing de eventos', 'mkt', 'thiago.rocha', 'paulo.reis', ['patricia.gomes'],
     1, 'no_prazo', 38, 38, 20, 60, 'g3', 12, 'Inscrições online nos eventos', 'i17')
proj('p12', 'Roteirização de entregas', 'log', 'marcos.lima', 'carla.mendes', ['diego.martins', 'andre.luz'],
     3, 'no_prazo', 81, 81, 60, 220, 'g1', 20, 'Rotas 15% mais curtas', 'i23')
proj('p13', 'Base de conhecimento unificada', 'atend', 'julia.costa', 'fernanda.lopes', ['andre.luz', 'julia.costa'],
     5, 'em_risco', 31, 40, 80, 180, 'g2', 55, 'Um só lugar para consultar respostas', 'i08')
proj('p06', 'Conciliação bancária', 'fin', 'bruno.souza', 'carla.mendes', ['rafael.dias', 'camila.nunes'],
     8, 'aguardando_aprovacao', 7, 7, 510, 520, 'g1', 100, 'Fechamento bancário diário', 'i02')
proj('p14', 'Painel comercial', 'vendas', 'thiago.rocha', 'paulo.reis', ['sofia.brito', 'diego.martins'],
     10, 'aguardando_aprovacao', 5, 5, 260, 280, 'g3', 85, 'Visão única do funil', None)
for k, nm in enumerate(['Cadastro de clientes v2', 'Extrato por e-mail', 'Assinatura digital de contratos',
                        'Controle de férias', 'Etiquetas de envio', 'Pesquisa NPS', 'Relatório de custos',
                        'Agenda de visitas', 'Importador de planilhas']):
    proj(f'c{k + 1:02d}', nm, ['fin', 'atend', 'vendas', 'pessoas', 'log', 'atend', 'fin', 'vendas', 'mkt'][k],
         ['bruno.souza', 'julia.costa', 'thiago.rocha', 'renata.alves', 'marcos.lima', 'julia.costa', 'bruno.souza',
          'thiago.rocha', 'thiago.rocha'][k], 'carla.mendes', ['rafael.dias'], 12, 'concluido', -20 - k, -20 - k,
         200, 200, None, 150 + k * 5, '')
for k, nm in enumerate(['Integração com marketplace', 'Cobrança por Pix', 'App do motorista', 'Portal do fornecedor',
                        'Assistente de contratos']):
    proj(f'q{k + 1:02d}', nm, ['vendas', 'fin', 'log', 'fin', 'pessoas'][k],
         ['thiago.rocha', 'bruno.souza', 'marcos.lima', 'bruno.souza', 'renata.alves'][k], 'carla.mendes', [],
         0, 'fila', 90 + k * 10, 90 + k * 10, 0, 300, None, 0, '')

# ------------------------------------------------------------ tarefas (p01)
TASKS = []


def task(key, title, desc, hours, who, status, sprint=4, pr=None):
    TASKS.append(dict(key=key, projectId='p01', title=title, description=desc, hours=hours, assignee=who,
                      status=status, sprint=sprint, pr=pr))


task('REC-41', 'Régua de lembretes por e-mail', 'Como Financeiro, quero lembrar o cliente 3 dias antes do vencimento.', 6, 'rafael.dias', 'todo')
task('REC-44', 'Relatório de inadimplência', 'Lista diária de boletos vencidos por cliente.', 8, 'camila.nunes', 'todo')
task('REC-45', 'Ajustar layout do boleto', 'Novo logotipo e campo de multa.', 3, 'felipe.araujo', 'todo')
task('REC-38', 'Baixa automática do pagamento', 'Quando o banco confirma, o boleto vira pago sozinho.', 12, 'rafael.dias', 'doing')
task('REC-40', 'Multa por atraso no cálculo', 'Aplicar 2% + juros diários.', 5, 'camila.nunes', 'doing')
task('REC-39', 'Envio por e-mail com modelo novo', 'PR #131 aguardando aprovação de 1 revisor.', 4, 'rafael.dias', 'review', pr=131)
task('REC-37', 'Testes da conciliação', 'Cobertura acima de 80%.', 6, 'felipe.araujo', 'review', pr=129)
task('REC-30', 'Cálculo de juros no boleto', 'Mesclado na main ontem às 14:32.', 8, 'rafael.dias', 'done', pr=128)
task('REC-31', 'Regras de vencimento por segmento', 'Publicado para a diretoria.', 8, 'camila.nunes', 'done', pr=124)
task('REC-32', 'Cadastro de clientes unificado', 'Mesclado na main.', 10, 'felipe.araujo', 'done', pr=119)
task('REC-33', 'Modelo de e-mail', 'Mesclado na main.', 2, 'rafael.dias', 'done', pr=117)
for k in range(7):
    task(f'REC-{10 + k}', ['Modelagem do boleto', 'Integração com o banco', 'Tela de cobrança', 'Cadastro de regras',
                           'Fila de envio', 'Logs de cobrança', 'Permissões da tela'][k],
         'Concluída em sprint anterior.', 6 + k, ['rafael.dias', 'camila.nunes', 'felipe.araujo'][k % 3], 'done', sprint=3)

CHANGES = [
    dict(id='m1', projectId='p01', kind='Alteração', title='Incluir campo de multa no boleto', when='Reunião de 05/12', status='Pedida'),
    dict(id='m2', projectId='p01', kind='Alteração', title='Enviar cópia do boleto ao financeiro', when='Reunião de 05/12', status='Pedida'),
    dict(id='m3', projectId='p01', kind='Reunião', title='Revisão de escopo com o setor', when='Agendada para 11/12 às 14h', status='Agendada'),
]
ACCEPT = [
    dict(id='a1', projectId='p01', stage=6, text='Todos os testes passaram · 12 PRs mesclados', hoursAgo=20),
    dict(id='a2', projectId='p07', stage=4, text='18 histórias criadas no Jira · estimativa 160 h', hoursAgo=30),
]
PRIO = [
    dict(id='r1', projectId='p04', overProjectId='p05', requester='marcos.lima', reason='inventário anual em 20/12',
         enterFromDays=14, enterToDays=10, pausedFromDays=14, pausedToDays=28, status='open'),
]
BACKLOG = [
    dict(id='b1', title='Régua de lembretes antes do vencimento', projectId='p01', origin='Reunião 05/12 · Carla', value='Alto', urgency='Alta', effort=6),
    dict(id='b2', title='Exportar inadimplência para Excel', projectId='p01', origin='Alteração pedida pelo setor', value='Médio', urgency='Média', effort=4),
    dict(id='b3', title='Segunda via pelo WhatsApp', projectId='p07', origin='Ideia do Atendimento', value='Alto', urgency='Baixa', effort=16),
    dict(id='b4', title='Trocar ícones da tela de boletos', projectId='p07', origin='Protótipo · v2', value='Baixo', urgency='Baixa', effort=2),
]
CAPACITY = [  # sprint 4 da equipe do PO
    dict(username='rafael.dias', used=38, capacity=32),
    dict(username='julia.costa', used=24, capacity=26),
    dict(username='camila.nunes', used=18, capacity=26),
]

# ------------------------------------------------------------------- pessoas
USERS = [
    ('ana.lima', 'Ana Lima', 'diretoria', [], 'Diretora de operações', '(47) 99999-0000'),
    ('roberto.dias', 'Roberto Dias', 'diretoria', [], 'Diretor de tecnologia', '(47) 99999-0001'),
    ('carla.mendes', 'Carla Mendes', 'gestao', ['fin', 'log'], 'Gestora financeira', '(47) 99999-0002'),
    ('paulo.reis', 'Paulo Reis', 'gestao', ['vendas', 'mkt'], 'Gestor comercial', '(47) 99999-0003'),
    ('fernanda.lopes', 'Fernanda Lopes', 'gestao', ['atend', 'pessoas'], 'Gestora de pessoas e suporte', '(47) 99999-0004'),
    ('bruno.souza', 'Bruno Souza', 'po', ['fin'], 'Product owner', '(47) 99999-0005'),
    ('julia.costa', 'Júlia Costa', 'po', ['atend'], 'Product owner', '(47) 99999-0006'),
    ('marcos.lima', 'Marcos Lima', 'po', ['log'], 'Product owner', '(47) 99999-0007'),
    ('renata.alves', 'Renata Alves', 'po', ['pessoas'], 'Product owner', '(47) 99999-0008'),
    ('thiago.rocha', 'Thiago Rocha', 'po', ['vendas', 'mkt'], 'Product owner', '(47) 99999-0009'),
    ('rafael.dias', 'Rafael Dias', 'desenvolvedor', ['fin'], 'Desenvolvedor', '(47) 99999-0010'),
    ('camila.nunes', 'Camila Nunes', 'desenvolvedor', ['fin'], 'Desenvolvedora', '(47) 99999-0011'),
    ('felipe.araujo', 'Felipe Araújo', 'desenvolvedor', ['fin'], 'Desenvolvedor', '(47) 99999-0012'),
    ('andre.luz', 'André Luz', 'desenvolvedor', ['atend', 'log'], 'Desenvolvedor', '(47) 99999-0013'),
    ('sofia.brito', 'Sofia Brito', 'desenvolvedor', ['vendas'], 'Desenvolvedora', '(47) 99999-0014'),
    ('diego.martins', 'Diego Martins', 'desenvolvedor', ['vendas', 'log'], 'Desenvolvedor', '(47) 99999-0015'),
    ('patricia.gomes', 'Patrícia Gomes', 'desenvolvedor', ['mkt', 'pessoas'], 'Desenvolvedora', '(47) 99999-0016'),
    ('larissa.prado', 'Larissa Prado', 'desenvolvedor', ['pessoas'], 'Desenvolvedora', '(47) 99999-0017'),
]
LAST_ACCESS_H = {'ana.lima': 0, 'roberto.dias': 26, 'carla.mendes': 3, 'paulo.reis': 50, 'bruno.souza': 2, 'julia.costa': 5}

NOTIFS = [
    dict(to='ana.lima', kind='risk', title='Integração com o CRM atrasou', body='Vendas · prazo era 01/12, agora 19/12', hint='Você recebe porque é diretoria', hoursAgo=0.08, link='/painel/riscos'),
    dict(to='ana.lima', kind='overlap', title='Nova sobreposição detectada', body='Financeiro × Vendas · 87% semelhantes', hint='A IA comparou o escopo das duas iniciativas', hoursAgo=1, link='/painel/sobreposicoes/o1'),
    dict(to='ana.lima', kind='priority', title='Pedido de prioridade aguardando você', body='App de inventário quer passar à frente', hint='Você aprova pedidos de prioridade', hoursAgo=3, link='/projetos'),
    dict(to='ana.lima', kind='ok', title='Conciliação bancária chegou à homologação', body='Financeiro · etapa 8 de 12', hint='', hoursAgo=26, link='/projetos/p06', read=True),
    dict(to='ana.lima', kind='source', title='Planilha da Logística sem atualização', body='12 dias sem alteração', hint='Você segue esta fonte', hoursAgo=30, link='/fontes', read=True),
    dict(to='carla.mendes', kind='source', title='Planilha da Logística sem atualização', body='12 dias sem alteração · você é responsável pelas fontes', hint='', hoursAgo=29, link='/fontes'),
    dict(to='carla.mendes', kind='risk', title='App de inventário parado', body='Logística · sem atividade há 12 dias', hint='', hoursAgo=40, link='/painel/riscos'),
    dict(to='bruno.souza', kind='ok', title='2 aceites esperam você', body='Cobrança automática · Etapa 6 e Portal de boletos · Etapa 4', hint='', hoursAgo=20, link='/projetos/meus'),
    dict(to='rafael.dias', kind='ok', title='2 entregas aguardam sua revisão', body='Revise o resumo da IA antes de publicar', hint='', hoursAgo=6, link='/entregas'),
]

SOURCES_EXTRA = dict(summariesToday=41)

META = dict(
    quarterPlan=200, cancelled=14, duplicated=6, prevQuarterWeekly=[4, 6, 8, 9, 10, 12, 13, 14, 15, 16, 17, 14, 14],
    prevAlignmentPct=88, prevOnTimePct=80, prevRiskCount=2, prevHours=3134,
    risksOpen=[2, 3, 3, 5, 4, 6, 5, 4], risksResolved=[1, 1, 2, 2, 3, 3, 4, 5],
    delayReasons=[['Aguardando outra área', 9], ['Dependência externa', 5], ['Escopo mudou', 4],
                  ['Falta de pessoa', 2], ['Ambiente / infraestrutura', 1]],
    avgDelayDays=4.2,
)

# -------------------------------------------------------------- validações
def check():
    ok = True

    def eq(label, got, want):
        nonlocal ok
        flag = 'OK ' if got == want else 'ERRO'
        if got != want:
            ok = False
        print(f'  [{flag}] {label}: {got}' + ('' if got == want else f' (esperado {want})'))

    print('Conferências do seed:')
    eq('iniciativas', len(INI), 24)
    eq('unidades', len(U), 6)
    for uid, u in U.items():
        s = sum(i['deliveries'] for i in INI if i['unitId'] == uid)
        eq(f'entregas {uid} = soma semanal', s, sum(u['weekly']))
    eq('entregas total', sum(i['deliveries'] for i in INI), 148)
    eq('iniciativas por unidade', sorted(sum(1 for i in INI if i['unitId'] == u) for u in U), [3, 3, 3, 4, 5, 6])
    eq('horas Financeiro', sum(i['hours'] for i in INI if i['unitId'] == 'fin'), 1120)
    sem = [i for i in INI if not i['goalId']]
    eq('horas sem objetivo', sum(i['hours'] for i in sem), 171)
    eq('prev quarter soma', sum(META['prevQuarterWeekly']), 152)
    eq('projetos', len(PROJ), 28)
    em = [p for p in PROJ if p['status'] in ('no_prazo', 'em_risco', 'atrasado')]
    eq('projetos em andamento', len(em), 12)
    eq('  no prazo', sum(p['status'] == 'no_prazo' for p in em), 8)
    eq('  em risco', sum(p['status'] == 'em_risco' for p in em), 2)
    eq('  atrasados', sum(p['status'] == 'atrasado' for p in em), 2)
    eq('aguardando aprovação', sum(p['status'] == 'aguardando_aprovacao' for p in PROJ), 2)
    eq('concluídos', sum(p['status'] == 'concluido' for p in PROJ), 9)
    eq('fila', sum(p['status'] == 'fila' for p in PROJ), 5)
    eq('tarefas p01', len(TASKS), 18)
    eq('tarefas concluídas p01', sum(t['status'] == 'done' for t in TASKS), 11)
    eq('tarefas sprint 4', sum(t['sprint'] == 4 for t in TASKS), 11)
    eq('pessoas', len(USERS), 18)
    ids = {i['id'] for i in INI}
    for d in DEL:
        if d['initiativeId'] not in ids:
            ok = False
            print('  [ERRO] entrega com iniciativa inexistente', d)
    unames = {u[0] for u in USERS}
    for d in DEL:
        if d['author'] not in unames:
            ok = False
            print('  [ERRO] autor inexistente', d['author'])
    for p in PROJ:
        for w in [p['po'], p['requester']] + p['team']:
            if w not in unames:
                ok = False
                print('  [ERRO] pessoa inexistente em projeto', p['id'], w)
    for o in OVER:
        if o['aId'] not in ids or o['bId'] not in ids:
            ok = False
            print('  [ERRO] sobreposição inválida', o['id'])
    by_goal = {}
    for i in INI:
        by_goal[i['goalId']] = by_goal.get(i['goalId'], 0) + i['hours']
    total = sum(by_goal.values())
    print('  horas por objetivo:', by_goal, 'total', total)
    alinhadas = sum(1 for i in INI if i['goalId'])
    print(f'  alinhamento: {alinhadas}/24 = {round(100 * alinhadas / 24)}%  | esforço alinhado: {round(100 * (1 - 171 / total))}%')
    print('  em risco:', sum(1 for i in INI if i['status'] in ('atrasado', 'em_risco', 'parado')))
    return ok


def main():
    if not check():
        print('Seed inconsistente; nada foi escrito.')
        return 1
    data = dict(
        users=[dict(username=u, name=n, role=r, units=us, job=j, phone=ph,
                    accessHoursAgo=LAST_ACCESS_H.get(u, 24 + 7 * k))
               for k, (u, n, r, us, j, ph) in enumerate(USERS)],
        units=list(U.values()), goals=GOALS, initiatives=INI, deliveries=DEL, overlaps=OVER,
        projects=PROJ, tasks=TASKS, changes=CHANGES, acceptances=ACCEPT, priorityRequests=PRIO,
        backlog=BACKLOG, capacity=CAPACITY, notifications=NOTIFS, sourcesExtra=SOURCES_EXTRA, meta=META)
    text = json.dumps(data, ensure_ascii=False, separators=(',', ':'))
    assert "'''" not in text
    OUT.parent.mkdir(parents=True, exist_ok=True)
    OUT.write_text(
        "// GERADO por tool/gen_seed.py — não edite à mão.\n"
        "// Dados de demonstração do Radar (tempos relativos ao primeiro start).\n\n"
        "const String seedJson = r'''" + text + "''';\n", encoding='utf-8')
    print(f'Escrito {OUT} ({len(text) // 1024} KB)')
    return 0


if __name__ == '__main__':
    sys.exit(main())
