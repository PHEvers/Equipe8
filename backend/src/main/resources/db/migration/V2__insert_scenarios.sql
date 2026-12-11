INSERT INTO role (role_name, description, enabled)
VALUES
    ('ROLE_USER', 'Usuario padrao da operacao (dev, QA, tester, suporte)', TRUE),
    ('ROLE_GESTOR', 'Gestor de unidade de negocio, projetos e aprovacao de timesheets', TRUE),
    ('ROLE_ADMIN', 'Administrador global do sistema GMUD', TRUE)
ON CONFLICT (role_name) DO NOTHING;

INSERT INTO permissao (codigo, descricao, enabled)
VALUES
    ('PROJETO_LER', 'Visualizar projetos, epicos, sprints e tarefas', TRUE),
    ('PROJETO_ESCREVER', 'Criar e editar projetos, epicos, sprints e tarefas', TRUE),
    ('KANBAN_MOVER', 'Movimentar cards e comentar nos quadros Kanban', TRUE),
    ('TIMESHEET_LANCAR', 'Registrar sessoes de timer e lancamentos no timesheet', TRUE),
    ('TIMESHEET_APROVAR', 'Aprovar ou rejeitar timesheets submetidos', TRUE),
    ('GOVERNANCA_EXECUTIVA', 'Gerenciar riscos, sobreposicoes de escopo e decisoes executivas', TRUE),
    ('ADMIN_GERIR', 'Gerenciar usuarios, roles, permissoes e unidades de negocio', TRUE)
ON CONFLICT (codigo) DO NOTHING;

INSERT INTO role_permissao (role_id, permissao_id)
SELECT r.id, p.id
FROM role r
JOIN permissao p ON TRUE
WHERE r.role_name = 'ROLE_ADMIN'
ON CONFLICT (role_id, permissao_id) DO NOTHING;

INSERT INTO role_permissao (role_id, permissao_id)
SELECT r.id, p.id
FROM role r
JOIN permissao p ON p.codigo IN (
    'PROJETO_LER', 'PROJETO_ESCREVER', 'KANBAN_MOVER',
    'TIMESHEET_LANCAR', 'TIMESHEET_APROVAR', 'GOVERNANCA_EXECUTIVA'
)
WHERE r.role_name = 'ROLE_GESTOR'
ON CONFLICT (role_id, permissao_id) DO NOTHING;

INSERT INTO role_permissao (role_id, permissao_id)
SELECT r.id, p.id
FROM role r
JOIN permissao p ON p.codigo IN (
    'PROJETO_LER', 'PROJETO_ESCREVER', 'KANBAN_MOVER', 'TIMESHEET_LANCAR'
)
WHERE r.role_name = 'ROLE_USER'
ON CONFLICT (role_id, permissao_id) DO NOTHING;

INSERT INTO app_user (username, email, password, full_name, cargo_funcao, enabled)
VALUES
    (
        'admin',
        'admin@gmud.local',
        '$2a$10$r.onnlwQHsdFcNZSOu7ZYOvkc5i9o8MVlpiaU9U6MxCWyon0eXXzK',
        'Administrator',
        'Administrador do Sistema',
        TRUE
    ),
    (
        'gestor',
        'gestor@gmud.local',
        '$2a$10$r.onnlwQHsdFcNZSOu7ZYOvkc5i9o8MVlpiaU9U6MxCWyon0eXXzK',
        'System Manager',
        'Gestor do Sistema',
        TRUE
    ),	
    (
        'user',
        'user@gmud.local',
        '$2a$10$r.onnlwQHsdFcNZSOu7ZYOvkc5i9o8MVlpiaU9U6MxCWyon0eXXzK',
        'System User',
        'Usuario Padrao',
        TRUE
    )
ON CONFLICT (username) DO NOTHING;

INSERT INTO user_role (user_id, role_id)
SELECT u.id, r.id
FROM app_user u
CROSS JOIN role r
WHERE
    (u.username = 'admin' AND r.role_name IN ('ROLE_ADMIN', 'ROLE_GESTOR', 'ROLE_USER'))
    OR
    (u.username = 'user' AND r.role_name = 'ROLE_USER')
    OR
    (u.username = 'gestor' AND r.role_name = 'ROLE_GESTOR')	
ON CONFLICT (user_id, role_id) DO NOTHING;

INSERT INTO unidade_negocio (codigo, nome, cidade_uf, centro_custo_padrao, descricao, ativo)
VALUES
    ('1', 'Blumenau', 'Blumenau / SC', 'CC-1101', 'Unidade Gestora 1 — Gestor: Rafael Almeida', TRUE),
    ('2', 'São Paulo', 'São Paulo / SP', 'CC-2101', 'Unidade Gestora 2 — Gestor: Marcelo Vieira', TRUE)
ON CONFLICT (codigo) DO NOTHING;

INSERT INTO equipe (unidade_negocio_id, codigo, nome, descricao, ativo)
SELECT
    un.id,
    v.codigo,
    v.nome,
    v.descricao,
    TRUE
FROM (
    VALUES
        ('1', 'EQ-BLU-CORE', 'Engenharia & Produto Blumenau', 'Squads de produto, pagamentos e plataformas em Blumenau'),
        ('1', 'EQ-BLU-QA-SUP', 'Qualidade & Suporte Blumenau', 'Times de QA, testes e atendimento operacional em Blumenau'),
        ('2', 'EQ-SP-PLAT', 'Engenharia & Operações São Paulo', 'Squads de plataforma e atendimento da unidade de São Paulo')
) AS v(cod_ug, codigo, nome, descricao)
JOIN unidade_negocio un ON un.codigo = v.cod_ug
ON CONFLICT (unidade_negocio_id, codigo) DO NOTHING;

INSERT INTO app_user (
    username, email, password, full_name, cargo_funcao,
    capacidade_semanal_horas, taxa_hora_padrao, enabled
)
VALUES
    ('ana.silva', 'ana.silva@nexosoft.com.br', '$2a$10$r.onnlwQHsdFcNZSOu7ZYOvkc5i9o8MVlpiaU9U6MxCWyon0eXXzK', 'Ana Silva', 'Desenvolvedora Full Stack Sênior', 40.00, 165.00, TRUE),
    ('bruno.costa', 'bruno.costa@nexosoft.com.br', '$2a$10$r.onnlwQHsdFcNZSOu7ZYOvkc5i9o8MVlpiaU9U6MxCWyon0eXXzK', 'Bruno Costa', 'Desenvolvedor Backend Pleno', 40.00, 130.00, TRUE),
    ('carla.mendes', 'carla.mendes@nexosoft.com.br', '$2a$10$r.onnlwQHsdFcNZSOu7ZYOvkc5i9o8MVlpiaU9U6MxCWyon0eXXzK', 'Carla Mendes', 'Analista de QA Sênior', 40.00, 120.00, TRUE),
    ('diego.santos', 'diego.santos@nexosoft.com.br', '$2a$10$r.onnlwQHsdFcNZSOu7ZYOvkc5i9o8MVlpiaU9U6MxCWyon0eXXzK', 'Diego Santos', 'Engenheiro DevOps Pleno', 40.00, 145.00, TRUE),
    ('fernanda.lima', 'fernanda.lima@nexosoft.com.br', '$2a$10$r.onnlwQHsdFcNZSOu7ZYOvkc5i9o8MVlpiaU9U6MxCWyon0eXXzK', 'Fernanda Lima', 'UX/UI Designer Sênior', 40.00, 140.00, TRUE),
    ('gabriel.oliveira', 'gabriel.oliveira@nexosoft.com.br', '$2a$10$r.onnlwQHsdFcNZSOu7ZYOvkc5i9o8MVlpiaU9U6MxCWyon0eXXzK', 'Gabriel Oliveira', 'Desenvolvedor Frontend Júnior', 40.00, 85.00, TRUE),
    ('juliana.rocha', 'juliana.rocha@nexosoft.com.br', '$2a$10$r.onnlwQHsdFcNZSOu7ZYOvkc5i9o8MVlpiaU9U6MxCWyon0eXXzK', 'Juliana Rocha', 'Analista de Suporte N2', 40.00, 95.00, TRUE),
    ('rafael.almeida', 'rafael.almeida@nexosoft.com.br', '$2a$10$r.onnlwQHsdFcNZSOu7ZYOvkc5i9o8MVlpiaU9U6MxCWyon0eXXzK', 'Rafael Almeida', 'Arquiteto de Software', 40.00, 210.00, TRUE),
    ('mariana.ferreira', 'mariana.ferreira@nexosoft.com.br', '$2a$10$r.onnlwQHsdFcNZSOu7ZYOvkc5i9o8MVlpiaU9U6MxCWyon0eXXzK', 'Mariana Ferreira', 'Product Owner', 40.00, 155.00, TRUE),
    ('lucas.pereira', 'lucas.pereira@nexosoft.com.br', '$2a$10$r.onnlwQHsdFcNZSOu7ZYOvkc5i9o8MVlpiaU9U6MxCWyon0eXXzK', 'Lucas Pereira', 'Desenvolvedor Full Stack Sênior', 40.00, 165.00, TRUE),
    ('ana.souza', 'ana.souza@nexotech.com.br', '$2a$10$r.onnlwQHsdFcNZSOu7ZYOvkc5i9o8MVlpiaU9U6MxCWyon0eXXzK', 'Ana Souza', 'Product Owner / Scrum Master', 40.00, NULL, TRUE),
    ('carlos.lima', 'carlos.lima@nexotech.com.br', '$2a$10$r.onnlwQHsdFcNZSOu7ZYOvkc5i9o8MVlpiaU9U6MxCWyon0eXXzK', 'Carlos Lima', 'Dev Sênior — Backend', 40.00, NULL, TRUE),
    ('bruno.almeida', 'bruno.almeida@nexotech.com.br', '$2a$10$r.onnlwQHsdFcNZSOu7ZYOvkc5i9o8MVlpiaU9U6MxCWyon0eXXzK', 'Bruno Almeida', 'Dev Sênior — Backend/Integrações', 40.00, NULL, TRUE),
    ('julia.mendes', 'julia.mendes@nexotech.com.br', '$2a$10$r.onnlwQHsdFcNZSOu7ZYOvkc5i9o8MVlpiaU9U6MxCWyon0eXXzK', 'Júlia Mendes', 'Dev Pleno — Full Stack', 40.00, NULL, TRUE),
    ('camila.ribeiro', 'camila.ribeiro@nexotech.com.br', '$2a$10$r.onnlwQHsdFcNZSOu7ZYOvkc5i9o8MVlpiaU9U6MxCWyon0eXXzK', 'Camila Ribeiro', 'Dev Pleno — Frontend', 40.00, NULL, TRUE),
    ('pedro.alves', 'pedro.alves@nexotech.com.br', '$2a$10$r.onnlwQHsdFcNZSOu7ZYOvkc5i9o8MVlpiaU9U6MxCWyon0eXXzK', 'Pedro Alves', 'Dev Júnior', 40.00, NULL, TRUE),
    ('mariana.costa', 'mariana.costa@nexotech.com.br', '$2a$10$r.onnlwQHsdFcNZSOu7ZYOvkc5i9o8MVlpiaU9U6MxCWyon0eXXzK', 'Mariana Costa', 'QA Sênior', 40.00, NULL, TRUE),
    ('thiago.nogueira', 'thiago.nogueira@nexotech.com.br', '$2a$10$r.onnlwQHsdFcNZSOu7ZYOvkc5i9o8MVlpiaU9U6MxCWyon0eXXzK', 'Thiago Nogueira', 'QA Júnior', 40.00, NULL, TRUE),
    ('rafael.santos', 'rafael.santos@nexotech.com.br', '$2a$10$r.onnlwQHsdFcNZSOu7ZYOvkc5i9o8MVlpiaU9U6MxCWyon0eXXzK', 'Rafael Santos', 'Tester / Homologação', 40.00, NULL, TRUE),
    ('fernanda.oliveira', 'fernanda.oliveira@nexotech.com.br', '$2a$10$r.onnlwQHsdFcNZSOu7ZYOvkc5i9o8MVlpiaU9U6MxCWyon0eXXzK', 'Fernanda Oliveira', 'Analista de Suporte N1', 40.00, NULL, TRUE),
    ('paula.martins', 'paula.martins@nexotech.com.br', '$2a$10$r.onnlwQHsdFcNZSOu7ZYOvkc5i9o8MVlpiaU9U6MxCWyon0eXXzK', 'Paula Martins', 'Suporte N1 / Sucesso do Cliente', 40.00, NULL, TRUE),
    ('lucas.ferreira', 'lucas.ferreira@nexotech.com.br', '$2a$10$r.onnlwQHsdFcNZSOu7ZYOvkc5i9o8MVlpiaU9U6MxCWyon0eXXzK', 'Lucas Ferreira', 'Suporte N2 / DevOps', 40.00, NULL, TRUE),
    ('marcelo.vieira', 'marcelo.vieira@nexosoft.com.br', '$2a$10$r.onnlwQHsdFcNZSOu7ZYOvkc5i9o8MVlpiaU9U6MxCWyon0eXXzK', 'Marcelo Vieira', 'Gestor da Unidade / Arquiteto de Software', 40.00, 200.00, TRUE),
    ('ricardo.nogueira', 'ricardo.nogueira@nexosoft.com.br', '$2a$10$r.onnlwQHsdFcNZSOu7ZYOvkc5i9o8MVlpiaU9U6MxCWyon0eXXzK', 'Ricardo Nogueira', 'Desenvolvedor Full Stack Sênior', 40.00, 170.00, TRUE),
    ('felipe.ramos', 'felipe.ramos@nexosoft.com.br', '$2a$10$r.onnlwQHsdFcNZSOu7ZYOvkc5i9o8MVlpiaU9U6MxCWyon0eXXzK', 'Felipe Ramos', 'Desenvolvedor Backend Pleno', 40.00, 135.00, TRUE),
    ('camila.duarte', 'camila.duarte@nexosoft.com.br', '$2a$10$r.onnlwQHsdFcNZSOu7ZYOvkc5i9o8MVlpiaU9U6MxCWyon0eXXzK', 'Camila Duarte', 'Analista de QA Pleno', 40.00, 115.00, TRUE),
    ('beatriz.santos', 'beatriz.santos@nexosoft.com.br', '$2a$10$r.onnlwQHsdFcNZSOu7ZYOvkc5i9o8MVlpiaU9U6MxCWyon0eXXzK', 'Beatriz Santos', 'Analista de Suporte N1', 40.00, 90.00, TRUE)
ON CONFLICT (username) DO NOTHING;

INSERT INTO user_role (user_id, role_id)
SELECT u.id, r.id
FROM app_user u
CROSS JOIN role r
WHERE r.role_name = 'ROLE_USER'
  AND u.username NOT IN ('admin', 'gestor', 'user')
ON CONFLICT (user_id, role_id) DO NOTHING;

INSERT INTO user_role (user_id, role_id)
SELECT u.id, r.id
FROM app_user u
CROSS JOIN role r
WHERE r.role_name = 'ROLE_GESTOR'
  AND u.username IN ('rafael.almeida', 'marcelo.vieira', 'mariana.ferreira', 'ana.souza')
ON CONFLICT (user_id, role_id) DO NOTHING;

WITH rel_gestor (colab, gestor) AS (
    VALUES
        ('Ana Silva', 'Rafael Almeida'),
        ('Bruno Costa', 'Rafael Almeida'),
        ('Carla Mendes', 'Mariana Ferreira'),
        ('Diego Santos', 'Rafael Almeida'),
        ('Fernanda Lima', 'Mariana Ferreira'),
        ('Gabriel Oliveira', 'Ana Silva'),
        ('Juliana Rocha', 'Mariana Ferreira'),
        ('Mariana Ferreira', 'Rafael Almeida'),
        ('Lucas Pereira', 'Rafael Almeida'),
        ('Ricardo Nogueira', 'Marcelo Vieira'),
        ('Felipe Ramos', 'Marcelo Vieira'),
        ('Camila Duarte', 'Marcelo Vieira'),
        ('Beatriz Santos', 'Marcelo Vieira')
)
UPDATE app_user u
SET gestor_id = g.id
FROM rel_gestor r
JOIN app_user g ON g.full_name = r.gestor
WHERE u.full_name = r.colab
  AND u.gestor_id IS DISTINCT FROM g.id;

INSERT INTO user_unidade_negocio (user_id, unidade_negocio_id, gestor_unidade)
SELECT u.id, un.id, TRUE
FROM app_user u
CROSS JOIN unidade_negocio un
WHERE u.username = 'admin'
ON CONFLICT (user_id, unidade_negocio_id) DO NOTHING;

WITH vinculo_ug (full_name, cod_ug, is_gestor_ug) AS (
    VALUES
        ('Ana Silva', '1', FALSE),
        ('Bruno Costa', '1', FALSE),
        ('Carla Mendes', '1', FALSE),
        ('Diego Santos', '1', FALSE),
        ('Fernanda Lima', '1', FALSE),
        ('Gabriel Oliveira', '1', FALSE),
        ('Juliana Rocha', '1', FALSE),
        ('Rafael Almeida', '1', TRUE),
        ('Mariana Ferreira', '1', FALSE),
        ('Lucas Pereira', '1', FALSE),
        ('Ana Souza', '1', FALSE),
        ('Carlos Lima', '1', FALSE),
        ('Bruno Almeida', '1', FALSE),
        ('Júlia Mendes', '1', FALSE),
        ('Camila Ribeiro', '1', FALSE),
        ('Pedro Alves', '1', FALSE),
        ('Mariana Costa', '1', FALSE),
        ('Thiago Nogueira', '1', FALSE),
        ('Rafael Santos', '1', FALSE),
        ('Fernanda Oliveira', '1', FALSE),
        ('Paula Martins', '1', FALSE),
        ('Lucas Ferreira', '1', FALSE),
        ('Marcelo Vieira', '2', TRUE),
        ('Ricardo Nogueira', '2', FALSE),
        ('Felipe Ramos', '2', FALSE),
        ('Camila Duarte', '2', FALSE),
        ('Beatriz Santos', '2', FALSE)
)
INSERT INTO user_unidade_negocio (user_id, unidade_negocio_id, gestor_unidade)
SELECT u.id, un.id, v.is_gestor_ug
FROM vinculo_ug v
JOIN app_user u ON u.full_name = v.full_name
JOIN unidade_negocio un ON un.codigo = v.cod_ug
ON CONFLICT (user_id, unidade_negocio_id) DO NOTHING;

INSERT INTO user_unidade_negocio (user_id, unidade_negocio_id, gestor_unidade)
SELECT
    u.id,
    un.id,
    TRUE
FROM app_user u
CROSS JOIN unidade_negocio un
WHERE u.username = 'gestor'
ON CONFLICT (user_id, unidade_negocio_id) DO NOTHING;

WITH vinculo_eq (full_name, cod_eq) AS (
    VALUES
        ('Ana Silva', 'EQ-BLU-CORE'),
        ('Bruno Costa', 'EQ-BLU-CORE'),
        ('Diego Santos', 'EQ-BLU-CORE'),
        ('Fernanda Lima', 'EQ-BLU-CORE'),
        ('Gabriel Oliveira', 'EQ-BLU-CORE'),
        ('Rafael Almeida', 'EQ-BLU-CORE'),
        ('Mariana Ferreira', 'EQ-BLU-CORE'),
        ('Lucas Pereira', 'EQ-BLU-CORE'),
        ('Ana Souza', 'EQ-BLU-CORE'),
        ('Carlos Lima', 'EQ-BLU-CORE'),
        ('Bruno Almeida', 'EQ-BLU-CORE'),
        ('Júlia Mendes', 'EQ-BLU-CORE'),
        ('Camila Ribeiro', 'EQ-BLU-CORE'),
        ('Pedro Alves', 'EQ-BLU-CORE'),
        ('Carla Mendes', 'EQ-BLU-QA-SUP'),
        ('Juliana Rocha', 'EQ-BLU-QA-SUP'),
        ('Mariana Costa', 'EQ-BLU-QA-SUP'),
        ('Thiago Nogueira', 'EQ-BLU-QA-SUP'),
        ('Rafael Santos', 'EQ-BLU-QA-SUP'),
        ('Fernanda Oliveira', 'EQ-BLU-QA-SUP'),
        ('Paula Martins', 'EQ-BLU-QA-SUP'),
        ('Lucas Ferreira', 'EQ-BLU-QA-SUP'),
        ('Marcelo Vieira', 'EQ-SP-PLAT'),
        ('Ricardo Nogueira', 'EQ-SP-PLAT'),
        ('Felipe Ramos', 'EQ-SP-PLAT'),
        ('Camila Duarte', 'EQ-SP-PLAT'),
        ('Beatriz Santos', 'EQ-SP-PLAT')
)
INSERT INTO equipe_membro (equipe_id, user_id, data_entrada, ativo)
SELECT eq.id, u.id, DATE '2026-12-01', TRUE
FROM vinculo_eq v
JOIN equipe eq ON eq.codigo = v.cod_eq
JOIN app_user u ON u.full_name = v.full_name
ON CONFLICT (equipe_id, user_id) DO NOTHING;

INSERT INTO cliente (codigo, nome, segmento, responsavel_conta_id, ativo)
SELECT
    v.codigo,
    v.nome,
    v.segmento,
    u.id,
    TRUE
FROM (
    VALUES
        ('CLI-001', 'Banco Horizonte S.A.', 'Banco', 'Rafael Almeida'),
        ('CLI-002', 'VarejoMax Comércio Ltda', 'Varejo', 'Mariana Ferreira'),
        ('CLI-003', 'SaúdeVida Operadora Ltda', 'Saúde', 'Mariana Ferreira'),
        ('CLI-004', 'LogiTrans Transportes Ltda', 'Logística', 'Rafael Almeida'),
        ('CLI-005', 'EducaMais Educação Ltda', 'Educação', 'Ana Silva'),
        ('CLI-006', 'Distribuidora Alfa', 'Distribuição / Atacado', 'Ana Souza'),
        ('CLI-007', 'Varejo BomPreço', 'Varejo', 'Carlos Lima'),
        ('CLI-008', 'Logística TransRápido', 'Logística', 'Bruno Almeida'),
        ('CLI-009', 'Clínica VidaPlena', 'Saúde', 'Paula Martins'),
        ('CLI-010', 'Construtora Alicerce', 'Construção civil', 'Fernanda Oliveira'),
        ('CLI-999', 'Interno', 'Interno', 'Ana Silva')
) AS v(codigo, nome, segmento, resp_nome)
LEFT JOIN app_user u ON u.full_name = v.resp_nome
ON CONFLICT (codigo) DO NOTHING;

INSERT INTO contrato (
    cliente_id, codigo, nome, centro_custo, modelo_cobranca,
    data_inicio, data_fim, horas_contratadas, valor_hora,
    valor_total_orcado, moeda, ativo
)
SELECT
    c.id,
    v.codigo,
    v.nome,
    v.centro_custo,
    v.modelo_cobranca,
    v.data_inicio,
    v.data_fim,
    v.horas_contratadas,
    v.valor_hora,
    v.valor_total_orcado,
    'BRL',
    TRUE
FROM (
    VALUES
        ('CLI-001', 'CTR-BHZ-2026', 'Contrato Banco Horizonte - Mobile & Pix', 'CC-1101', 'TIME_MATERIAL', DATE '2026-01-01', DATE '2026-12-31', 2400.00, 165.00, 396000.00),
        ('CLI-002', 'CTR-VRM-2026', 'Contrato VarejoMax - Omnichannel & Sustentacao', 'CC-1201', 'TIME_MATERIAL', DATE '2026-01-01', DATE '2026-12-31', 1600.00, 140.00, 224000.00),
        ('CLI-004', 'CTR-LGT-2026', 'Contrato LogiTrans - Cloud AWS & WMS', 'CC-1301', 'DEDICATED_TEAM', DATE '2026-02-01', DATE '2026-12-31', 1800.00, 155.00, 279000.00),
        ('CLI-005', 'CTR-EDM-2026', 'Contrato EducaMais - Plataforma EAD 3.0', 'CC-1401', 'FIXED_PRICE', DATE '2026-03-01', DATE '2026-12-31', 800.00, 110.00, 88000.00),
        ('CLI-003', 'CTR-SVD-2026', 'Contrato SaudeVida - Prontuario Eletronico', 'CC-1501', 'TIME_MATERIAL', DATE '2026-03-01', DATE '2026-12-31', 1000.00, 145.00, 145000.00),
        ('CLI-999', 'CTR-INT-2026', 'Contrato Interno - Capacitacao e Governanca', 'CC-9001', 'DEDICATED_TEAM', DATE '2026-01-01', DATE '2026-12-31', 600.00, 85.00, 51000.00),
        ('CLI-006', 'CTR-DAL-2026', 'Contrato Distribuidora Alfa - ERP e Portal', 'CC-1601', 'TIME_MATERIAL', DATE '2026-01-01', DATE '2026-12-31', 800.00, 125.00, 100000.00),
        ('CLI-007', 'CTR-VBP-2026', 'Contrato Varejo BomPreço - Checkout e ERP', 'CC-1701', 'TIME_MATERIAL', DATE '2026-01-01', DATE '2026-12-31', 700.00, 120.00, 84000.00),
        ('CLI-008', 'CTR-LTR-2026', 'Contrato Logística TransRápido - App de Vendas', 'CC-1801', 'DEDICATED_TEAM', DATE '2026-01-01', DATE '2026-12-31', 900.00, 145.00, 130500.00),
        ('CLI-009', 'CTR-CVP-2026', 'Contrato Clínica VidaPlena - Portal do Cliente', 'CC-1901', 'TIME_MATERIAL', DATE '2026-01-01', DATE '2026-12-31', 600.00, 115.00, 69000.00),
        ('CLI-010', 'CTR-ALC-2026', 'Contrato Construtora Alicerce - ERP', 'CC-2001', 'FIXED_PRICE', DATE '2026-01-01', DATE '2026-12-31', 500.00, 130.00, 65000.00)
) AS v(cli_cod, codigo, nome, centro_custo, modelo_cobranca, data_inicio, data_fim, horas_contratadas, valor_hora, valor_total_orcado)
JOIN cliente c ON c.codigo = v.cli_cod
ON CONFLICT (codigo) DO NOTHING;

INSERT INTO projeto (
    unidade_negocio_id, equipe_id, cliente_id, contrato_id, gestor_id,
    codigo, centro_custo, nome, objetivo_estrategico, status, prioridade,
    alinhamento_estrategico_pct, percentual_conclusao, orcamento_previsto,
    margem_prevista_pct, em_risco, ativo
)
SELECT
    un.id,
    eq.id,
    c.id,
    ctr.id,
    g.id,
    p.codigo,
    p.centro_custo,
    p.nome,
    p.objetivo_estrategico,
    p.status,
    p.prioridade,
    p.alinhamento_pct,
    p.conclusao_pct,
    p.orc_prev,
    p.margem_pct,
    p.em_risco,
    TRUE
FROM (
    VALUES
        ('1', 'EQ-BLU-CORE', 'Banco Horizonte S.A.', 'CTR-BHZ-2026', 'Rafael Almeida', 'PRJ-1101', 'CC-1101', 'App Mobile Banking 2.0', 'Experiência Digital & Cobrança', 'EM_ANDAMENTO', 'ALTA', 92.00, 78.00, 220000.00, 28.00, FALSE),
        ('1', 'EQ-BLU-CORE', 'Banco Horizonte S.A.', 'CTR-BHZ-2026', 'Rafael Almeida', 'PRJ-1102', 'CC-1102', 'API Pagamentos Pix', 'Eficiência Operacional & Pagamentos', 'EM_ANDAMENTO', 'ALTA', 95.00, 65.00, 176000.00, 30.00, TRUE),
        ('1', 'EQ-BLU-CORE', 'VarejoMax Comércio Ltda', 'CTR-VRM-2026', 'Mariana Ferreira', 'PRJ-1201', 'CC-1201', 'E-commerce Omnichannel', 'Crescimento de Receita & Omnichannel', 'EM_ANDAMENTO', 'ALTA', 85.00, 70.00, 140000.00, 25.00, TRUE),
        ('1', 'EQ-BLU-QA-SUP', 'VarejoMax Comércio Ltda', 'CTR-VRM-2026', 'Mariana Ferreira', 'PRJ-1202', 'CC-1202', 'Sustentação E-commerce', 'Estabilidade & Confiabilidade', 'EM_ANDAMENTO', 'ALTA', 80.00, 75.00, 84000.00, 22.00, FALSE),
        ('1', 'EQ-BLU-CORE', 'SaúdeVida Operadora Ltda', 'CTR-SVD-2026', 'Mariana Ferreira', 'PRJ-1501', 'CC-1501', 'Prontuário Eletrônico', 'Experiência Digital em Saúde', 'EM_ANDAMENTO', 'MEDIA', 82.00, 50.00, 145000.00, 26.00, FALSE),
        ('1', 'EQ-BLU-CORE', 'LogiTrans Transportes Ltda', 'CTR-LGT-2026', 'Rafael Almeida', 'PRJ-1301', 'CC-1301', 'Migração Cloud AWS', 'Infraestrutura Escalável & Cloud', 'EM_ANDAMENTO', 'ALTA', 88.00, 62.00, 139500.00, 27.00, FALSE),
        ('1', 'EQ-BLU-CORE', 'LogiTrans Transportes Ltda', 'CTR-LGT-2026', 'Rafael Almeida', 'PRJ-1302', 'CC-1302', 'ERP Logístico WMS', 'Eficiência Operacional Logística', 'EM_ANDAMENTO', 'ALTA', 74.00, 52.00, 139500.00, 27.00, TRUE),
        ('1', 'EQ-BLU-CORE', 'EducaMais Educação Ltda', 'CTR-EDM-2026', 'Ana Silva', 'PRJ-1401', 'CC-1401', 'Plataforma EAD 3.0', 'Experiência Digital Educacional', 'EM_ANDAMENTO', 'MEDIA', 79.00, 58.00, 88000.00, 20.00, FALSE),
        ('1', 'EQ-BLU-CORE', 'Interno', 'CTR-INT-2026', 'Ana Silva', 'PRJ-9001', 'CC-9001', 'Interno — Capacitação', 'Capacitação Técnica & Governança', 'EM_ANDAMENTO', 'BAIXA', 75.00, 45.00, 51000.00, 0.00, FALSE),
        ('1', 'EQ-BLU-CORE', 'Distribuidora Alfa', 'CTR-DAL-2026', 'Ana Souza', 'PRJ-NEXO-01', NULL, 'Nexo ERP + Portal do Cliente', 'Eficiência Operacional & Portal', 'EM_ANDAMENTO', 'ALTA', 84.00, 60.00, 65000.00, 24.00, FALSE),
        ('1', 'EQ-BLU-CORE', 'Varejo BomPreço', 'CTR-VBP-2026', 'Carlos Lima', 'PRJ-NEXO-02', NULL, 'Checkout e Pagamentos Nexo', 'Crescimento de Receita & Checkout', 'EM_ANDAMENTO', 'ALTA', 81.00, 55.00, 55000.00, 24.00, FALSE),
        ('1', 'EQ-BLU-CORE', 'Logística TransRápido', 'CTR-LTR-2026', 'Bruno Almeida', 'PRJ-NEXO-03', NULL, 'App Nexo Vendas', 'Mobilidade Comercial', 'EM_ANDAMENTO', 'ALTA', 83.00, 48.00, 60000.00, 25.00, FALSE),
        ('1', 'EQ-BLU-QA-SUP', 'Clínica VidaPlena', 'CTR-CVP-2026', 'Paula Martins', 'PRJ-NEXO-04', NULL, 'Portal do Cliente Nexo', 'Autoatendimento do Cliente', 'EM_ANDAMENTO', 'MEDIA', 78.00, 40.00, 45000.00, 23.00, FALSE),
        ('1', 'EQ-BLU-CORE', 'Construtora Alicerce', 'CTR-ALC-2026', 'Fernanda Oliveira', 'PRJ-NEXO-05', NULL, 'Nexo ERP', 'Eficiência Operacional', 'EM_ANDAMENTO', 'MEDIA', 76.00, 42.00, 50000.00, 22.00, FALSE),
        ('2', 'EQ-SP-PLAT', 'Banco Horizonte S.A.', 'CTR-BHZ-2026', 'Marcelo Vieira', 'PRJ-2101', 'CC-2101', 'App Mobile Banking 2.0 — UG São Paulo', 'Experiência Digital & Cobrança', 'EM_ANDAMENTO', 'ALTA', 88.00, 60.00, 110000.00, 28.00, FALSE),
        ('2', 'EQ-SP-PLAT', 'Banco Horizonte S.A.', 'CTR-BHZ-2026', 'Marcelo Vieira', 'PRJ-2102', 'CC-2102', 'API Pagamentos Pix — UG São Paulo', 'Eficiência Operacional & Pagamentos', 'EM_ANDAMENTO', 'ALTA', 86.00, 54.00, 90000.00, 29.00, FALSE),
        ('2', 'EQ-SP-PLAT', 'VarejoMax Comércio Ltda', 'CTR-VRM-2026', 'Marcelo Vieira', 'PRJ-2103', 'CC-2103', 'E-commerce / Sustentação — UG São Paulo', 'Estabilidade & Confiabilidade', 'EM_ANDAMENTO', 'ALTA', 82.00, 66.00, 85000.00, 25.00, FALSE)
) AS p(
    cod_ug, cod_eq, cli_nome, cod_ctr, gestor_nome, codigo, centro_custo, nome,
    objetivo_estrategico, status, prioridade, alinhamento_pct, conclusao_pct,
    orc_prev, margem_pct, em_risco
)
JOIN unidade_negocio un ON un.codigo = p.cod_ug
LEFT JOIN equipe eq ON eq.codigo = p.cod_eq AND eq.unidade_negocio_id = un.id
LEFT JOIN cliente c ON c.nome = p.cli_nome
LEFT JOIN contrato ctr ON ctr.codigo = p.cod_ctr AND ctr.cliente_id = c.id
LEFT JOIN app_user g ON g.full_name = p.gestor_nome
ON CONFLICT (unidade_negocio_id, codigo) DO NOTHING;

INSERT INTO integracao (
    unidade_negocio_id, equipe_id, nome, tipo, sistema, descricao, ativo, ultima_sincronizacao
)
SELECT
    un.id,
    eq.id,
    v.nome,
    v.tipo,
    v.sistema,
    v.descricao,
    TRUE,
    v.sync_em::timestamptz
FROM (
    VALUES
        ('1', 'EQ-BLU-CORE', 'GitHub - Repositórios Core & Billing', 'CODE_REPOSITORY', 'GITHUB', 'Commits, PRs e status de builds das equipes de engenharia', '2026-12-10 18:30:00-03'),
        ('1', 'EQ-BLU-QA-SUP', 'Jira - Boards de Produto, QA & Suporte', 'ISSUE_TRACKER', 'JIRA', 'Sprints, roadmaps, bugs, homologações e chamados', '2026-12-10 18:25:00-03'),
        ('1', 'EQ-BLU-CORE', 'Planilhas Operacionais - Capacidade & Entregas', 'SPREADSHEET', 'SHEETS', 'Controle operacional de entregas e acompanhamento de unidades', '2026-12-10 18:00:00-03'),
        ('2', 'EQ-SP-PLAT', 'GitHub - UG São Paulo', 'CODE_REPOSITORY', 'GITHUB', 'Pull requests e releases da unidade de São Paulo', '2026-12-10 18:20:00-03')
) AS v(cod_ug, cod_eq, nome, tipo, sistema, descricao, sync_em)
JOIN unidade_negocio un ON un.codigo = v.cod_ug
LEFT JOIN equipe eq ON eq.codigo = v.cod_eq AND eq.unidade_negocio_id = un.id
WHERE NOT EXISTS (
    SELECT 1 FROM integracao i WHERE i.nome = v.nome
);

WITH alloc_seed (colab_nome, cod_ctr, cod_proj, valor_hora) AS (
    VALUES
        ('Ana Silva', 'CTR-BHZ-2026', 'PRJ-1101', 165.00),
        ('Bruno Costa', 'CTR-BHZ-2026', 'PRJ-1102', 130.00),
        ('Lucas Pereira', 'CTR-LGT-2026', 'PRJ-1302', 165.00),
        ('Gabriel Oliveira', 'CTR-EDM-2026', 'PRJ-1401', 85.00),
        ('Gabriel Oliveira', 'CTR-INT-2026', 'PRJ-9001', 85.00),
        ('Diego Santos', 'CTR-LGT-2026', 'PRJ-1301', 145.00),
        ('Carla Mendes', 'CTR-VRM-2026', 'PRJ-1201', 120.00),
        ('Juliana Rocha', 'CTR-VRM-2026', 'PRJ-1202', 95.00),
        ('Ricardo Nogueira', 'CTR-BHZ-2026', 'PRJ-2101', 170.00),
        ('Felipe Ramos', 'CTR-BHZ-2026', 'PRJ-2102', 135.00),
        ('Camila Duarte', 'CTR-VRM-2026', 'PRJ-2103', 115.00),
        ('Beatriz Santos', 'CTR-VRM-2026', 'PRJ-2103', 90.00),
        ('Marcelo Vieira', 'CTR-BHZ-2026', 'PRJ-2101', 200.00)
)
INSERT INTO alocacao_profissional (
    user_id, contrato_id, projeto_id, data_inicio,
    percentual_alocacao, horas_semanais, valor_hora, faturavel, ativo
)
SELECT
    u.id,
    ctr.id,
    proj.id,
    DATE '2026-12-01',
    100.00,
    40.00,
    a.valor_hora,
    TRUE,
    TRUE
FROM alloc_seed a
JOIN app_user u ON u.full_name = a.colab_nome
JOIN contrato ctr ON ctr.codigo = a.cod_ctr
LEFT JOIN projeto proj ON proj.codigo = a.cod_proj
WHERE NOT EXISTS (
    SELECT 1
    FROM alocacao_profissional ap
    WHERE ap.user_id = u.id
      AND ap.contrato_id = ctr.id
      AND ap.projeto_id IS NOT DISTINCT FROM proj.id
);

INSERT INTO epico (projeto_id, codigo, nome, ativo)
SELECT proj.id, e.codigo, e.nome, TRUE
FROM (
    VALUES
        ('EP-01', 'Portal do Cliente'),
        ('EP-02', 'Pagamentos'),
        ('EP-03', 'ERP Financeiro'),
        ('EP-04', 'App de Vendas'),
        ('EP-05', 'BI e Relatórios'),
        ('EP-06', 'Plataforma e Performance'),
        ('EP-07', 'App Mobile Banking 2.0'),
        ('EP-08', 'API Pagamentos Pix'),
        ('EP-09', 'E-commerce Omnichannel'),
        ('EP-10', 'Sustentação E-commerce'),
        ('EP-11', 'Migração Cloud AWS'),
        ('EP-12', 'ERP Logístico WMS'),
        ('EP-13', 'Plataforma EAD 3.0'),
        ('EP-14', 'Interno — Capacitação')
) AS e(codigo, nome)
JOIN projeto proj ON proj.codigo = 'PRJ-1101'
ON CONFLICT (projeto_id, codigo) DO NOTHING;

INSERT INTO sprint (unidade_negocio_id, equipe_id, nome, objetivo, data_inicio, data_fim, capacidade_pontos, status)
SELECT
    un.id,
    eq.id,
    s.nome,
    s.objetivo,
    s.data_inicio,
    s.data_fim,
    s.capacidade,
    s.status
FROM (
    VALUES
        ('Sprint 24', 'Lançar o Portal do Cliente v2 (SSO/2FA e pedidos) e estabilizar os pagamentos do checkout', DATE '2026-12-01', DATE '2026-12-14', 70, 'EM_ANDAMENTO'),
        ('Sprint 25', 'ERP Financeiro (conciliação bancária) e homologação do checkout com o Varejo BomPreço', DATE '2026-12-15', DATE '2026-12-29', 65, 'PLANEJADA'),
        ('Backlog', 'Itens priorizados aguardando alocação: BI de vendas e cache distribuído do Portal', NULL, NULL, 0, 'BACKLOG')
) AS s(nome, objetivo, data_inicio, data_fim, capacidade, status)
JOIN unidade_negocio un ON un.codigo = '1'
LEFT JOIN equipe eq ON eq.codigo = 'EQ-BLU-CORE' AND eq.unidade_negocio_id = un.id
ON CONFLICT (unidade_negocio_id, nome) DO NOTHING;

INSERT INTO kanban_board (unidade_negocio_id, equipe_id, projeto_id, codigo, nome, tipo, ativo)
SELECT
    un.id,
    eq.id,
    proj.id,
    b.codigo,
    b.nome,
    b.tipo,
    TRUE
FROM (
    VALUES
        ('BRD-DEV', 'Dev', 'TEAM', 'EQ-BLU-CORE'),
        ('BRD-QA', 'QA', 'QA', 'EQ-BLU-QA-SUP'),
        ('BRD-TST', 'Tester', 'TESTER', 'EQ-BLU-QA-SUP'),
        ('BRD-SUP', 'Suporte', 'SUPPORT', 'EQ-BLU-QA-SUP')
) AS b(codigo, nome, tipo, cod_eq)
JOIN unidade_negocio un ON un.codigo = '1'
LEFT JOIN equipe eq ON eq.codigo = b.cod_eq AND eq.unidade_negocio_id = un.id
JOIN projeto proj ON proj.codigo = 'PRJ-1101' AND proj.unidade_negocio_id = un.id
ON CONFLICT (codigo) DO NOTHING;

INSERT INTO kanban_coluna (
    board_id, codigo, nome, categoria, tipo_coluna, posicao, limite_wip, descricao, ativo
)
SELECT
    kb.id,
    c.col_id,
    c.col_nome,
    c.categoria,
    c.tipo_coluna,
    c.ordem,
    c.wip,
    c.descricao,
    TRUE
FROM (
    VALUES
        ('BRD-DEV', 'COL-DEV-01', 'Backlog', 'BACKLOG', 'ENTRADA', 1, NULL, 'Tarefas do board Dev que estão na etapa ''Backlog''.'),
        ('BRD-DEV', 'COL-DEV-02', 'A Fazer', 'TODO', 'TRABALHO', 2, 5, 'Tarefas do board Dev que estão na etapa ''A Fazer''.'),
        ('BRD-DEV', 'COL-DEV-03', 'Em Desenvolvimento', 'IN_PROGRESS', 'TRABALHO', 3, 5, 'Tarefas do board Dev que estão na etapa ''Em Desenvolvimento''.'),
        ('BRD-DEV', 'COL-DEV-04', 'Code Review', 'REVIEW', 'TRABALHO', 4, 5, 'Tarefas do board Dev que estão na etapa ''Code Review''.'),
        ('BRD-DEV', 'COL-DEV-05', 'Pronto para QA', 'TESTING', 'TRABALHO', 5, 5, 'Tarefas do board Dev que estão na etapa ''Pronto para QA''.'),
        ('BRD-DEV', 'COL-DEV-06', 'Concluído', 'DONE', 'SAIDA', 6, NULL, 'Tarefas do board Dev que estão na etapa ''Concluído''.'),
        ('BRD-QA', 'COL-QA-01', 'A Testar', 'TODO', 'ENTRADA', 1, NULL, 'Tarefas do board QA que estão na etapa ''A Testar''.'),
        ('BRD-QA', 'COL-QA-02', 'Em Análise', 'IN_PROGRESS', 'TRABALHO', 2, 5, 'Tarefas do board QA que estão na etapa ''Em Análise''.'),
        ('BRD-QA', 'COL-QA-03', 'Em Teste', 'TESTING', 'TRABALHO', 3, 5, 'Tarefas do board QA que estão na etapa ''Em Teste''.'),
        ('BRD-QA', 'COL-QA-04', 'Bug Encontrado', 'BLOCKED', 'TRABALHO', 4, 5, 'Tarefas do board QA que estão na etapa ''Bug Encontrado''.'),
        ('BRD-QA', 'COL-QA-05', 'Aprovado', 'DONE', 'TRABALHO', 5, 5, 'Tarefas do board QA que estão na etapa ''Aprovado''.'),
        ('BRD-QA', 'COL-QA-06', 'Reprovado', 'CANCELLED', 'SAIDA', 6, NULL, 'Tarefas do board QA que estão na etapa ''Reprovado''.'),
        ('BRD-TST', 'COL-TST-01', 'Casos de Teste', 'TODO', 'ENTRADA', 1, NULL, 'Tarefas do board Tester que estão na etapa ''Casos de Teste''.'),
        ('BRD-TST', 'COL-TST-02', 'Execução', 'TESTING', 'TRABALHO', 2, 5, 'Tarefas do board Tester que estão na etapa ''Execução''.'),
        ('BRD-TST', 'COL-TST-03', 'Evidências', 'REVIEW', 'TRABALHO', 3, 5, 'Tarefas do board Tester que estão na etapa ''Evidências''.'),
        ('BRD-TST', 'COL-TST-04', 'Homologação', 'TESTING', 'TRABALHO', 4, 5, 'Tarefas do board Tester que estão na etapa ''Homologação''.'),
        ('BRD-TST', 'COL-TST-05', 'Aprovado p/ Produção', 'DONE', 'TRABALHO', 5, 5, 'Tarefas do board Tester que estão na etapa ''Aprovado p/ Produção''.'),
        ('BRD-TST', 'COL-TST-06', 'Concluído', 'DONE', 'SAIDA', 6, NULL, 'Tarefas do board Tester que estão na etapa ''Concluído''.'),
        ('BRD-SUP', 'COL-SUP-01', 'Novo Chamado', 'TODO', 'ENTRADA', 1, NULL, 'Tarefas do board Suporte que estão na etapa ''Novo Chamado''.'),
        ('BRD-SUP', 'COL-SUP-02', 'Triagem', 'IN_PROGRESS', 'TRABALHO', 2, 5, 'Tarefas do board Suporte que estão na etapa ''Triagem''.'),
        ('BRD-SUP', 'COL-SUP-03', 'Em Atendimento', 'IN_PROGRESS', 'TRABALHO', 3, 5, 'Tarefas do board Suporte que estão na etapa ''Em Atendimento''.'),
        ('BRD-SUP', 'COL-SUP-04', 'Aguardando Cliente', 'BLOCKED', 'TRABALHO', 4, 5, 'Tarefas do board Suporte que estão na etapa ''Aguardando Cliente''.'),
        ('BRD-SUP', 'COL-SUP-05', 'Resolvido', 'DONE', 'TRABALHO', 5, 5, 'Tarefas do board Suporte que estão na etapa ''Resolvido''.'),
        ('BRD-SUP', 'COL-SUP-06', 'Fechado', 'DONE', 'SAIDA', 6, NULL, 'Tarefas do board Suporte que estão na etapa ''Fechado''.')
) AS c(board_cod, col_id, col_nome, categoria, tipo_coluna, ordem, wip, descricao)
JOIN kanban_board kb ON kb.codigo = c.board_cod
ON CONFLICT (board_id, posicao) DO NOTHING;

INSERT INTO tarefa (
    projeto_id, epico_id, sprint_id, integracao_id, codigo, wbs,
    identificador_externo, titulo, resumo_ia, status, tipo, prioridade,
    story_points, estimativa_minutos, duracao_dias_uteis,
    data_inicio, data_previsao, data_conclusao, percentual_conclusao,
    bloqueada, motivo_bloqueio
)
SELECT
    proj.id,
    ep.id,
    sp.id,
    integ.id,
    t.codigo,
    t.wbs,
    'EXT-' || t.codigo,
    t.titulo,
    'Entrega sincronizada via ' || COALESCE(integ.sistema, 'MANUAL') || ' (' || t.codigo || ').',
    CASE
        WHEN t.bloqueada THEN 'BLOQUEADA'
        WHEN t.pct_concluido = 100 THEN 'CONCLUIDA'
        WHEN t.pct_concluido > 0 THEN 'EM_ANDAMENTO'
        WHEN t.sprint_nome = 'Backlog' THEN 'BACKLOG'
        ELSE 'A_FAZER'
    END,
    t.tipo,
    t.prioridade,
    t.story_points,
    t.estimativa_min,
    t.duracao_dias,
    t.dt_ini,
    t.dt_prev,
    t.dt_conc,
    t.pct_concluido,
    t.bloqueada,
    t.motivo_bloq
FROM (
    VALUES
        ('DEV-001', '1.1', 'Login SSO com autenticação em dois fatores (2FA)', 'FEATURE', 'ALTA', 'Portal do Cliente', 'Sprint 24', 8, 1440, 4, DATE '2026-12-01', DATE '2026-12-05', DATE '2026-12-05', 100.00, FALSE, NULL),
        ('DEV-002', '1.2', 'API de listagem e consulta de pedidos', 'FEATURE', 'ALTA', 'Portal do Cliente', 'Sprint 24', 5, 960, 4, DATE '2026-12-01', DATE '2026-12-04', DATE '2026-12-04', 100.00, FALSE, NULL),
        ('DEV-003', '1.3', 'Tela de detalhes do pedido no Portal', 'FEATURE', 'ALTA', 'Portal do Cliente', 'Sprint 24', 5, 960, 5, DATE '2026-12-07', DATE '2026-12-11', NULL, 80.00, FALSE, NULL),
        ('DEV-004', '1.4', 'Integração com gateway de pagamento (Pix e cartão)', 'FEATURE', 'CRITICA', 'Pagamentos', 'Sprint 24', 13, 1920, 6, DATE '2026-12-07', DATE '2026-12-14', NULL, 55.00, FALSE, NULL),
        ('DEV-005', '1.5', 'Correção de timeout no checkout', 'BUG', 'CRITICA', 'Pagamentos', 'Sprint 24', 3, 480, 3, DATE '2026-12-09', DATE '2026-12-11', NULL, 60.00, FALSE, NULL),
        ('DEV-006', '1.6', 'Módulo de contas a receber do Nexo ERP', 'FEATURE', 'ALTA', 'ERP Financeiro', 'Sprint 24', 8, 1680, 6, DATE '2026-12-07', DATE '2026-12-14', NULL, 60.00, FALSE, NULL),
        ('DEV-007', '1.7', 'Conciliação bancária automática (OFX)', 'FEATURE', 'ALTA', 'ERP Financeiro', 'Sprint 25', 8, 1440, 6, DATE '2026-12-15', DATE '2026-12-22', NULL, 0.00, FALSE, NULL),
        ('DEV-008', '1.8', 'Sincronização offline do app Nexo Vendas', 'FEATURE', 'ALTA', 'App de Vendas', 'Sprint 24', 8, 1440, 5, DATE '2026-12-08', DATE '2026-12-14', NULL, 55.00, FALSE, NULL),
        ('DEV-009', '1.9', 'Catálogo de produtos com foto no app de vendas', 'FEATURE', 'MEDIA', 'App de Vendas', 'Sprint 25', 5, 960, 4, DATE '2026-12-16', DATE '2026-12-21', NULL, 0.00, FALSE, NULL),
        ('DEV-010', '1.10', 'Dashboard de BI de vendas por região', 'FEATURE', 'MEDIA', 'BI e Relatórios', 'Backlog', 8, 1440, NULL, NULL, NULL, NULL, 0.00, FALSE, NULL),
        ('DEV-011', '1.11', 'Refatoração do módulo de relatórios gerenciais', 'TASK', 'MEDIA', 'BI e Relatórios', 'Sprint 25', 8, 1200, 4, DATE '2026-12-15', DATE '2026-12-19', NULL, 0.00, FALSE, NULL),
        ('DEV-012', '1.12', 'Pesquisa: cache distribuído p/ Portal (Spike)', 'SPIKE', 'BAIXA', 'Plataforma e Performance', 'Backlog', 3, 480, NULL, NULL, NULL, NULL, 0.00, FALSE, NULL),
        ('DEV-013', '1.13', 'Documentar endpoints da API pública', 'TASK', 'BAIXA', 'Portal do Cliente', 'Sprint 24', 2, 360, 2, DATE '2026-12-11', DATE '2026-12-14', NULL, 0.00, FALSE, NULL),
        ('DEV-014', '1.14', 'Correção do cálculo de frete no app', 'BUG', 'ALTA', 'App de Vendas', 'Sprint 24', 3, 480, 3, DATE '2026-12-08', DATE '2026-12-10', NULL, 90.00, FALSE, NULL),
        ('QA-001', '2.1', 'Testar login SSO e 2FA', 'TASK', 'ALTA', 'Portal do Cliente', 'Sprint 24', 3, 480, 2, DATE '2026-12-07', DATE '2026-12-08', DATE '2026-12-08', 100.00, FALSE, NULL),
        ('QA-002', '2.2', 'Validar API de pedidos (contrato e erros)', 'TASK', 'ALTA', 'Portal do Cliente', 'Sprint 24', 3, 480, 3, DATE '2026-12-09', DATE '2026-12-11', NULL, 65.00, FALSE, NULL),
        ('QA-003', '2.3', 'Bug: valor duplicado no carrinho do checkout', 'BUG', 'CRITICA', 'Pagamentos', 'Sprint 24', 2, 360, 2, DATE '2026-12-09', DATE '2026-12-10', NULL, 50.00, FALSE, NULL),
        ('QA-004', '2.4', 'Revisar critérios de aceite de contas a receber', 'TASK', 'MEDIA', 'ERP Financeiro', 'Sprint 24', 2, 240, 2, DATE '2026-12-10', DATE '2026-12-11', NULL, 25.00, FALSE, NULL),
        ('QA-005', '2.5', 'Testar conciliação bancária automática', 'TASK', 'MEDIA', 'ERP Financeiro', 'Sprint 25', 3, 480, 3, DATE '2026-12-16', DATE '2026-12-18', NULL, 0.00, FALSE, NULL),
        ('QA-006', '2.6', 'Regressão do app de vendas no Android', 'TASK', 'ALTA', 'App de Vendas', 'Sprint 24', 5, 720, 3, DATE '2026-12-09', DATE '2026-12-12', NULL, 50.00, FALSE, NULL),
        ('QA-007', '2.7', 'Teste de carga do Portal (500 usuários simultâneos)', 'TASK', 'ALTA', 'Plataforma e Performance', 'Sprint 25', 5, 720, 4, DATE '2026-12-17', DATE '2026-12-22', NULL, 0.00, FALSE, NULL),
        ('QA-008', '2.8', 'Relatório de BI com totais divergentes — reprovado', 'BUG', 'ALTA', 'BI e Relatórios', 'Sprint 24', 2, 360, 3, DATE '2026-12-09', DATE '2026-12-11', NULL, 40.00, FALSE, NULL),
        ('TST-001', '3.1', 'Criar casos de teste do checkout e pagamentos', 'TASK', 'ALTA', 'Pagamentos', 'Sprint 24', 3, 480, 3, DATE '2026-12-01', DATE '2026-12-03', DATE '2026-12-03', 100.00, FALSE, NULL),
        ('TST-002', '3.2', 'Executar regressão completa do Portal do Cliente', 'TASK', 'ALTA', 'Portal do Cliente', 'Sprint 24', 5, 720, 4, DATE '2026-12-08', DATE '2026-12-11', NULL, 60.00, FALSE, NULL),
        ('TST-003', '3.3', 'Coletar evidências p/ homologação do ERP Financeiro', 'TASK', 'MEDIA', 'ERP Financeiro', 'Sprint 24', 2, 360, 2, DATE '2026-12-10', DATE '2026-12-12', NULL, 50.00, FALSE, NULL),
        ('TST-004', '3.4', 'Homologação do checkout com o Varejo BomPreço', 'TASK', 'ALTA', 'Pagamentos', 'Sprint 25', 3, 480, 2, DATE '2026-12-15', DATE '2026-12-16', NULL, 0.00, TRUE, 'Sim - aguardando cliente'),
        ('TST-005', '3.5', 'Criar casos de teste do app Nexo Vendas', 'TASK', 'MEDIA', 'App de Vendas', 'Sprint 24', 3, 480, 3, DATE '2026-12-10', DATE '2026-12-14', NULL, 25.00, FALSE, NULL),
        ('TST-006', '3.6', 'Aprovar release 4.2 do Portal p/ produção', 'TASK', 'ALTA', 'Plataforma e Performance', 'Sprint 24', 2, 240, 2, DATE '2026-12-09', DATE '2026-12-10', DATE '2026-12-10', 100.00, FALSE, NULL),
        ('SUP-001', '4.1', 'Distribuidora Alfa sem acesso ao Portal', 'SUPORTE', 'ALTA', 'Portal do Cliente', NULL, 1, 120, 1, DATE '2026-12-08', DATE '2026-12-08', DATE '2026-12-08', 100.00, FALSE, NULL),
        ('SUP-002', '4.2', 'Erro 500 ao emitir relatório — Logística TransRápido', 'SUPORTE', 'CRITICA', 'BI e Relatórios', NULL, 2, 240, 2, DATE '2026-12-10', DATE '2026-12-11', NULL, 70.00, FALSE, NULL),
        ('SUP-003', '4.3', 'Dúvida sobre fatura do plano SaaS — Clínica VidaPlena', 'SUPORTE', 'MEDIA', 'ERP Financeiro', NULL, 1, 60, 3, DATE '2026-12-09', DATE '2026-12-11', NULL, 50.00, FALSE, NULL),
        ('SUP-004', '4.4', 'Solicitação de novo usuário admin — Construtora Alicerce', 'SUPORTE', 'MEDIA', 'Portal do Cliente', NULL, 1, 60, 2, DATE '2026-12-10', DATE '2026-12-11', NULL, 10.00, FALSE, NULL),
        ('SUP-005', '4.5', 'Lentidão do ERP pela manhã — Varejo BomPreço', 'SUPORTE', 'ALTA', 'Plataforma e Performance', NULL, 2, 240, 2, DATE '2026-12-10', DATE '2026-12-12', NULL, 0.00, FALSE, NULL),
        ('SUP-006', '4.6', 'Treinamento da equipe da Distribuidora Alfa no ERP', 'SUPORTE', 'MEDIA', 'ERP Financeiro', NULL, 2, 360, 3, DATE '2026-12-09', DATE '2026-12-12', NULL, 50.00, FALSE, NULL),
        ('SUP-007', '4.7', 'Impressora fiscal não comunica — Varejo BomPreço', 'SUPORTE', 'MEDIA', 'App de Vendas', NULL, 1, 120, 1, DATE '2026-12-07', DATE '2026-12-07', DATE '2026-12-07', 100.00, FALSE, NULL),
        ('SUP-008', '4.8', 'Exportar dados p/ o contador — Clínica VidaPlena', 'SUPORTE', 'BAIXA', 'ERP Financeiro', NULL, 1, 120, 2, DATE '2026-12-10', DATE '2026-12-13', NULL, 0.00, FALSE, NULL),
        ('DEV-015', '1.15', 'Extrato detalhado e comprovantes em PDF no app', 'FEATURE', 'ALTA', 'Portal do Cliente', 'Sprint 24', 5, 960, 4, DATE '2026-12-08', DATE '2026-12-11', NULL, 50.00, FALSE, NULL),
        ('DEV-016', '1.16', 'Webhook de confirmação de pagamento Pix', 'FEATURE', 'ALTA', 'Pagamentos', 'Sprint 24', 5, 960, 3, DATE '2026-12-09', DATE '2026-12-12', NULL, 0.00, FALSE, NULL),
        ('DEV-017', '1.17', 'Revisão de arquitetura e padrões da UG São Paulo', 'TASK', 'MEDIA', 'Plataforma e Performance', 'Sprint 24', 3, 480, 2, DATE '2026-12-09', DATE '2026-12-10', NULL, 50.00, FALSE, NULL),
        ('QA-009', '2.9', 'Regressão automatizada do checkout (Cypress)', 'TASK', 'ALTA', 'Pagamentos', 'Sprint 24', 3, 720, 4, DATE '2026-12-08', DATE '2026-12-11', NULL, 50.00, FALSE, NULL),
        ('SUP-009', '4.9', 'Atendimento N1 — chamados do e-commerce (UG São Paulo)', 'CHAMADO', 'MEDIA', 'Plataforma e Performance', NULL, 1, 480, 3, DATE '2026-12-09', DATE '2026-12-12', NULL, 50.00, FALSE, NULL)
) AS t(
    codigo, wbs, titulo, tipo, prioridade, epico_nome, sprint_nome,
    story_points, estimativa_min, duracao_dias, dt_ini, dt_prev, dt_conc,
    pct_concluido, bloqueada, motivo_bloq
)
JOIN projeto proj ON proj.codigo = 'PRJ-1101'
LEFT JOIN epico ep ON ep.nome = t.epico_nome AND ep.projeto_id = proj.id
LEFT JOIN sprint sp ON sp.nome = t.sprint_nome AND sp.unidade_negocio_id = proj.unidade_negocio_id
LEFT JOIN integracao integ ON integ.nome = CASE
        WHEN t.codigo LIKE 'DEV-%' THEN 'GitHub - Repositórios Core & Billing'
        WHEN t.codigo LIKE 'QA-%' OR t.codigo LIKE 'TST-%' OR t.codigo LIKE 'SUP-%' THEN 'Jira - Boards de Produto, QA & Suporte'
        ELSE 'Planilhas Operacionais - Capacidade & Entregas'
      END
ON CONFLICT (projeto_id, codigo) DO NOTHING;

INSERT INTO registro_externo (
    integracao_id, tipo_registro, identificador_externo, tarefa_id, dados_originais
)
SELECT
    t.integracao_id,
    CASE i.sistema
        WHEN 'GITHUB' THEN 'PULL_REQUEST'
        WHEN 'JIRA' THEN 'ISSUE'
        ELSE 'ROW'
    END,
    t.identificador_externo,
    t.id,
    jsonb_build_object(
        'source_system', i.sistema,
        'code', t.codigo,
        'title', t.titulo,
        'status', t.status,
        'progress_pct', t.percentual_conclusao,
        'blocked', t.bloqueada
    )
FROM tarefa t
JOIN integracao i ON i.id = t.integracao_id
WHERE t.integracao_id IS NOT NULL
  AND t.identificador_externo IS NOT NULL
ON CONFLICT (integracao_id, tipo_registro, identificador_externo) DO NOTHING;

WITH deps (cod_tarefa, cod_pred) AS (
    VALUES
        ('DEV-002', 'DEV-001'),
        ('DEV-003', 'DEV-002'),
        ('DEV-007', 'DEV-006'),
        ('DEV-009', 'DEV-008'),
        ('DEV-013', 'DEV-002'),
        ('DEV-014', 'DEV-008'),
        ('QA-001', 'DEV-001'),
        ('QA-002', 'DEV-002'),
        ('QA-003', 'DEV-004'),
        ('QA-005', 'DEV-007'),
        ('QA-006', 'DEV-008'),
        ('QA-008', 'DEV-011'),
        ('TST-003', 'DEV-006'),
        ('TST-004', 'DEV-004'),
        ('TST-005', 'DEV-008'),
        ('TST-006', 'TST-002')
)
UPDATE tarefa t
SET tarefa_predecessora_id = pred.id
FROM deps d
JOIN projeto proj ON proj.codigo = 'PRJ-1101'
JOIN tarefa pred ON pred.codigo = d.cod_pred AND pred.projeto_id = proj.id
WHERE t.projeto_id = proj.id
  AND t.codigo = d.cod_tarefa
  AND t.tarefa_predecessora_id IS DISTINCT FROM pred.id;

WITH resp_map (cod_tarefa, resp_nome) AS (
    VALUES
        ('DEV-001', 'Carlos Lima'),
        ('DEV-002', 'Bruno Almeida'),
        ('DEV-003', 'Camila Ribeiro'),
        ('DEV-004', 'Carlos Lima'),
        ('DEV-005', 'Júlia Mendes'),
        ('DEV-006', 'Bruno Almeida'),
        ('DEV-007', 'Pedro Alves'),
        ('DEV-008', 'Júlia Mendes'),
        ('DEV-009', 'Camila Ribeiro'),
        ('DEV-010', 'Pedro Alves'),
        ('DEV-011', 'Carlos Lima'),
        ('DEV-012', 'Bruno Almeida'),
        ('DEV-013', 'Camila Ribeiro'),
        ('DEV-014', 'Júlia Mendes'),
        ('QA-001', 'Mariana Costa'),
        ('QA-002', 'Mariana Costa'),
        ('QA-003', 'Thiago Nogueira'),
        ('QA-004', 'Thiago Nogueira'),
        ('QA-005', 'Mariana Costa'),
        ('QA-006', 'Thiago Nogueira'),
        ('QA-007', 'Mariana Costa'),
        ('QA-008', 'Thiago Nogueira'),
        ('TST-001', 'Rafael Santos'),
        ('TST-002', 'Rafael Santos'),
        ('TST-003', 'Rafael Santos'),
        ('TST-004', 'Rafael Santos'),
        ('TST-005', 'Rafael Santos'),
        ('TST-006', 'Rafael Santos'),
        ('SUP-001', 'Fernanda Oliveira'),
        ('SUP-002', 'Lucas Ferreira'),
        ('SUP-003', 'Paula Martins'),
        ('SUP-004', 'Fernanda Oliveira'),
        ('SUP-005', 'Lucas Ferreira'),
        ('SUP-006', 'Paula Martins'),
        ('SUP-007', 'Lucas Ferreira'),
        ('SUP-008', 'Paula Martins'),
        ('DEV-015', 'Ricardo Nogueira'),
        ('DEV-016', 'Felipe Ramos'),
        ('DEV-017', 'Marcelo Vieira'),
        ('QA-009', 'Camila Duarte'),
        ('SUP-009', 'Beatriz Santos')
)
INSERT INTO tarefa_responsavel (tarefa_id, user_id, papel_tarefa, responsavel_principal)
SELECT t.id, u.id, 'RESPONSAVEL', TRUE
FROM resp_map r
JOIN projeto proj ON proj.codigo = 'PRJ-1101'
JOIN tarefa t ON t.codigo = r.cod_tarefa AND t.projeto_id = proj.id
JOIN app_user u ON u.full_name = r.resp_nome
ON CONFLICT (tarefa_id, user_id, papel_tarefa) DO NOTHING;

WITH qa_map (cod_tarefa, qa_nome) AS (
    VALUES
        ('DEV-001', 'Mariana Costa'),
        ('DEV-002', 'Mariana Costa'),
        ('DEV-003', 'Mariana Costa'),
        ('DEV-004', 'Rafael Santos'),
        ('DEV-005', 'Mariana Costa'),
        ('DEV-006', 'Thiago Nogueira'),
        ('DEV-007', 'Mariana Costa'),
        ('DEV-008', 'Thiago Nogueira'),
        ('DEV-014', 'Mariana Costa'),
        ('DEV-015', 'Camila Duarte'),
        ('DEV-016', 'Camila Duarte')
)
INSERT INTO tarefa_responsavel (tarefa_id, user_id, papel_tarefa, responsavel_principal)
SELECT t.id, u.id, 'QA_TESTER', FALSE
FROM qa_map r
JOIN projeto proj ON proj.codigo = 'PRJ-1101'
JOIN tarefa t ON t.codigo = r.cod_tarefa AND t.projeto_id = proj.id
JOIN app_user u ON u.full_name = r.qa_nome
ON CONFLICT (tarefa_id, user_id, papel_tarefa) DO NOTHING;

WITH card_map (cod_tarefa, board_cod, col_nome, pos) AS (
    VALUES
        ('DEV-001', 'BRD-DEV', 'Concluído', 1),
        ('DEV-002', 'BRD-DEV', 'Concluído', 2),
        ('DEV-003', 'BRD-DEV', 'Code Review', 1),
        ('DEV-004', 'BRD-DEV', 'Em Desenvolvimento', 1),
        ('DEV-005', 'BRD-DEV', 'Em Desenvolvimento', 2),
        ('DEV-006', 'BRD-DEV', 'Em Desenvolvimento', 3),
        ('DEV-007', 'BRD-DEV', 'A Fazer', 1),
        ('DEV-008', 'BRD-DEV', 'Em Desenvolvimento', 4),
        ('DEV-009', 'BRD-DEV', 'A Fazer', 2),
        ('DEV-010', 'BRD-DEV', 'Backlog', 1),
        ('DEV-011', 'BRD-DEV', 'A Fazer', 3),
        ('DEV-012', 'BRD-DEV', 'Backlog', 2),
        ('DEV-013', 'BRD-DEV', 'A Fazer', 4),
        ('DEV-014', 'BRD-DEV', 'Pronto para QA', 1),
        ('QA-001', 'BRD-QA', 'Aprovado', 1),
        ('QA-002', 'BRD-QA', 'Em Teste', 1),
        ('QA-003', 'BRD-QA', 'Bug Encontrado', 1),
        ('QA-004', 'BRD-QA', 'Em Análise', 1),
        ('QA-005', 'BRD-QA', 'A Testar', 1),
        ('QA-006', 'BRD-QA', 'Em Teste', 2),
        ('QA-007', 'BRD-QA', 'A Testar', 2),
        ('QA-008', 'BRD-QA', 'Reprovado', 1),
        ('TST-001', 'BRD-TST', 'Concluído', 1),
        ('TST-002', 'BRD-TST', 'Execução', 1),
        ('TST-003', 'BRD-TST', 'Evidências', 1),
        ('TST-004', 'BRD-TST', 'Homologação', 1),
        ('TST-005', 'BRD-TST', 'Casos de Teste', 1),
        ('TST-006', 'BRD-TST', 'Aprovado p/ Produção', 1),
        ('SUP-001', 'BRD-SUP', 'Resolvido', 1),
        ('SUP-002', 'BRD-SUP', 'Em Atendimento', 1),
        ('SUP-003', 'BRD-SUP', 'Aguardando Cliente', 1),
        ('SUP-004', 'BRD-SUP', 'Triagem', 1),
        ('SUP-005', 'BRD-SUP', 'Novo Chamado', 1),
        ('SUP-006', 'BRD-SUP', 'Em Atendimento', 2),
        ('SUP-007', 'BRD-SUP', 'Fechado', 1),
        ('SUP-008', 'BRD-SUP', 'Novo Chamado', 2),
        ('DEV-015', 'BRD-DEV', 'Em Desenvolvimento', 5),
        ('DEV-016', 'BRD-DEV', 'A Fazer', 5),
        ('DEV-017', 'BRD-DEV', 'Code Review', 2),
        ('QA-009', 'BRD-QA', 'Em Teste', 3),
        ('SUP-009', 'BRD-SUP', 'Em Atendimento', 3)
)
INSERT INTO kanban_card (board_id, coluna_id, tarefa_id, posicao)
SELECT kb.id, kc.id, t.id, cm.pos
FROM card_map cm
JOIN projeto proj ON proj.codigo = 'PRJ-1101'
JOIN tarefa t ON t.codigo = cm.cod_tarefa AND t.projeto_id = proj.id
JOIN kanban_board kb ON kb.codigo = cm.board_cod
JOIN kanban_coluna kc ON kc.board_id = kb.id AND kc.nome = cm.col_nome
ON CONFLICT (board_id, tarefa_id) DO NOTHING;

INSERT INTO kanban_card_historico (card_id, coluna_origem_id, coluna_destino_id, usuario_id, tempo_na_coluna_minutos)
SELECT kc.id, NULL, kc.coluna_id, u.id, 0
FROM kanban_card kc
JOIN app_user u ON u.username = 'admin'
WHERE NOT EXISTS (
    SELECT 1 FROM kanban_card_historico h WHERE h.card_id = kc.id
);

INSERT INTO timesheet (user_id, periodo_inicio, periodo_fim, status, submetido_em)
SELECT DISTINCT
    u.id,
    DATE '2026-12-01',
    DATE '2026-12-31',
    'SUBMITTED',
    TIMESTAMPTZ '2026-12-10 18:00:00-03'
FROM app_user u
WHERE u.full_name IN (
    'Ana Silva', 'Bruno Costa', 'Lucas Pereira', 'Gabriel Oliveira',
    'Diego Santos', 'Carla Mendes', 'Juliana Rocha', 'Ricardo Nogueira',
    'Felipe Ramos', 'Camila Duarte', 'Beatriz Santos', 'Marcelo Vieira'
)
ON CONFLICT (user_id, periodo_inicio, periodo_fim) DO NOTHING;

INSERT INTO timesheet_item (
    timesheet_id, projeto_id, contrato_id, alocacao_id, unidade_negocio_id,
    data_trabalho, hora_inicio, hora_fim, pausa_minutos,
    atividade, tipo_jornada, status, descricao,
    minutos_trabalhados, minutos_normais, minutos_extras,
    faturavel, pago, aprovado, aprovado_por, aprovado_em, taxa_hora_aplicada
)
SELECT
    ts.id,
    proj.id,
    proj.contrato_id,
    ap.id,
    un.id,
    i.dt_trab,
    i.hr_ini,
    i.hr_fim,
    i.pausa_min,
    i.atividade,
    CASE WHEN i.min_extras > 0 THEN 'HORA_EXTRA' ELSE 'NORMAL' END,
    CASE
        WHEN i.pago = TRUE THEN 'PAID'
        WHEN i.descricao ILIKE '%Pendente de aprovação%' OR i.descricao ILIKE '%Aguardando pagamento%' THEN 'PENDING'
        ELSE 'APPROVED'
    END,
    i.descricao,
    i.min_trab,
    i.min_norm,
    i.min_extras,
    i.faturavel,
    i.pago,
    CASE
        WHEN i.pago = TRUE THEN TRUE
        WHEN i.faturavel = FALSE THEN FALSE
        WHEN i.descricao ILIKE '%Pendente de aprovação%' OR i.descricao ILIKE '%Aguardando pagamento%' THEN FALSE
        ELSE TRUE
    END,
    CASE
        WHEN i.pago = TRUE OR (i.faturavel = TRUE AND NOT (i.descricao ILIKE '%Pendente de aprovação%' OR i.descricao ILIKE '%Aguardando pagamento%'))
            THEN gestor_aprov.id
        ELSE NULL
    END,
    CASE
        WHEN i.pago = TRUE OR (i.faturavel = TRUE AND NOT (i.descricao ILIKE '%Pendente de aprovação%' OR i.descricao ILIKE '%Aguardando pagamento%'))
            THEN TIMESTAMPTZ '2026-12-06 10:00:00-03'
        ELSE NULL
    END,
    i.taxa_hora
FROM (
    VALUES
        ('Ana Silva', 'PRJ-1101', '1', DATE '2026-12-01', TIME '09:00', TIME '18:00', 60, 'DEVELOPMENT', 'Implementação da autenticação biométrica (Face ID / digital), tela de consentimento e testes no Android e iOS.', 480, 480, 0, TRUE, TRUE, 165.00),
        ('Bruno Costa', 'PRJ-1102', '1', DATE '2026-12-01', TIME '09:00', TIME '18:00', 60, 'DEVELOPMENT', 'Desenvolvimento do endpoint POST /pix/pagamentos, validação do payload e retorno de status da transação.', 480, 480, 0, TRUE, TRUE, 130.00),
        ('Lucas Pereira', 'PRJ-1302', '1', DATE '2026-12-01', TIME '09:00', TIME '18:00', 60, 'DEVELOPMENT', 'Desenvolvimento da tela e da regra de separação (picking) por onda, com leitura de código de barras.', 480, 480, 0, TRUE, TRUE, 165.00),
        ('Gabriel Oliveira', 'PRJ-1401', '1', DATE '2026-12-01', TIME '09:00', TIME '18:00', 60, 'DEVELOPMENT', 'Desenvolvimento do player de vídeo com legenda, marcação de progresso e retomada da aula.', 480, 480, 0, TRUE, TRUE, 85.00),
        ('Ana Silva', 'PRJ-1101', '1', DATE '2026-12-02', TIME '09:00', TIME '18:00', 60, 'DEVELOPMENT', 'Geração de extrato e comprovantes em PDF, compartilhamento e ajustes de layout com o cliente.', 480, 480, 0, TRUE, TRUE, 165.00),
        ('Bruno Costa', 'PRJ-1102', '1', DATE '2026-12-02', TIME '09:00', TIME '19:00', 60, 'DEVELOPMENT', 'Validação de chave Pix, regras antifraude e testes de carga (500 transações/min). Dia com 9h: 1h extra.', 540, 480, 60, TRUE, TRUE, 130.00),
        ('Lucas Pereira', 'PRJ-1302', '1', DATE '2026-12-02', TIME '09:00', TIME '18:00', 60, 'DEVELOPMENT', 'Integração com coletores, fila de sincronização offline e tratamento de erros de leitura.', 480, 480, 0, TRUE, TRUE, 165.00),
        ('Diego Santos', 'PRJ-1301', '1', DATE '2026-12-02', TIME '09:00', TIME '18:00', 60, 'DEVELOPMENT', 'Provisionamento AWS com Terraform: VPC, ECS e RDS do ambiente de desenvolvimento.', 480, 480, 0, TRUE, TRUE, 145.00),
        ('Ana Silva', 'PRJ-1101', '1', DATE '2026-12-03', TIME '09:00', TIME '13:00', 0, 'CODE_REVIEW', 'Correção do crash no Android 14 (tela de login) e code review. Parte 1 do dia (manhã).', 240, 240, 0, TRUE, TRUE, 165.00),
        ('Ana Silva', 'PRJ-1101', '1', DATE '2026-12-03', TIME '14:00', TIME '20:00', 0, 'DEVELOPMENT', 'Integração do app com a API Pix e testes unitários. Parte 2 do dia: o dia soma 10h, então 2h caem como hora extra nesta linha.', 360, 240, 120, TRUE, FALSE, 165.00),
        ('Bruno Costa', 'PRJ-1102', '1', DATE '2026-12-03', TIME '09:00', TIME '18:00', 60, 'DEVELOPMENT', 'Ajuste do webhook de confirmação, logs estruturados e retry de notificações.', 480, 480, 0, TRUE, TRUE, 130.00),
        ('Carla Mendes', 'PRJ-1201', '1', DATE '2026-12-03', TIME '09:00', TIME '19:00', 60, 'TESTING', 'Automação Cypress do fluxo de compra e homologação estendida com o cliente. Dia com 9h: 1h extra.', 540, 480, 60, TRUE, TRUE, 120.00),
        ('Ana Silva', 'PRJ-1101', '1', DATE '2026-12-04', TIME '09:00', TIME '18:00', 60, 'DEVELOPMENT', 'Início da tela de cartões: listagem, bloqueio/desbloqueio e limite.', 480, 480, 0, TRUE, TRUE, 165.00),
        ('Bruno Costa', 'PRJ-1102', '1', DATE '2026-12-04', TIME '09:00', TIME '17:00', 60, 'DEVELOPMENT', 'Rotina de conciliação de pagamentos e relatório de divergências. Saída 1h mais cedo.', 420, 420, 0, TRUE, TRUE, 130.00),
        ('Gabriel Oliveira', 'PRJ-9001', '1', DATE '2026-12-04', TIME '09:00', TIME '13:00', 0, 'TRAINING', 'Estudo dirigido de React e acessibilidade (capacitação interna). Hora não billable.', 240, 240, 0, FALSE, FALSE, 85.00),
        ('Lucas Pereira', 'PRJ-1302', '1', DATE '2026-12-04', TIME '09:00', TIME '19:00', 60, 'DEVELOPMENT', 'Relatório de inventário e ajustes de performance SQL (índices). Dia com 9h: 1h extra. Aguardando pagamento.', 540, 480, 60, TRUE, FALSE, 165.00),
        ('Juliana Rocha', 'PRJ-1202', '1', DATE '2026-12-05', TIME '08:00', TIME '12:00', 0, 'SUPPORT', 'Plantão de sábado: monitoramento do e-commerce e fila de chamados N2.', 240, 240, 0, TRUE, TRUE, 95.00),
        ('Ana Silva', 'PRJ-1101', '1', DATE '2026-12-07', TIME '09:00', TIME '18:00', 60, 'PLANNING', 'Daily, refinamento do backlog com o cliente e continuidade da tela de cartões. Pendente de aprovação/pagamento.', 480, 480, 0, TRUE, FALSE, 165.00),
        ('Bruno Costa', 'PRJ-1102', '1', DATE '2026-12-07', TIME '09:00', TIME '18:00', 60, 'TESTING', 'Apoio à homologação da API Pix com o Banco Horizonte. Pendente de aprovação/pagamento.', 480, 480, 0, TRUE, FALSE, 130.00),
        ('Diego Santos', 'PRJ-1301', '1', DATE '2026-12-07', TIME '09:00', TIME '18:00', 60, 'OTHER', 'Alertas CloudWatch e dashboard de monitoramento da migração. Pendente de aprovação/pagamento.', 480, 480, 0, TRUE, FALSE, 145.00),
        ('Gabriel Oliveira', 'PRJ-1401', '1', DATE '2026-12-07', TIME '09:00', TIME '18:00', 60, 'DEVELOPMENT', 'Integração front-end com a API de certificados do aluno. Pendente de aprovação/pagamento.', 480, 480, 0, TRUE, FALSE, 85.00),
        ('Diego Santos', 'PRJ-1301', '1', DATE '2026-12-03', TIME '09:00', TIME '18:00', 60, 'DEVELOPMENT', 'Pipeline CI/CD com GitHub Actions e deploy automatizado do ambiente dev.', 480, 480, 0, TRUE, TRUE, 145.00),
        ('Diego Santos', 'PRJ-1301', '1', DATE '2026-12-04', TIME '09:00', TIME '18:00', 60, 'DEVELOPMENT', 'Ensaio (dry-run) da migração do banco legado para o RDS, com checklist de rollback.', 480, 480, 0, TRUE, TRUE, 145.00),
        ('Lucas Pereira', 'PRJ-1302', '1', DATE '2026-12-07', TIME '09:00', TIME '18:00', 60, 'CODE_REVIEW', 'Code review e início do módulo de expedição. Pendente de aprovação/pagamento.', 480, 480, 0, TRUE, FALSE, 165.00),
        ('Ricardo Nogueira', 'PRJ-2101', '2', DATE '2026-12-08', TIME '09:00', TIME '18:00', 60, 'DEVELOPMENT', 'Desenvolvimento da tela de extrato detalhado e exportação de comprovantes em PDF no app.', 480, 480, 0, TRUE, FALSE, 170.00),
        ('Felipe Ramos', 'PRJ-2102', '2', DATE '2026-12-08', TIME '09:00', TIME '18:00', 60, 'DEVELOPMENT', 'Implementação do webhook de confirmação de pagamento Pix e da fila de retentativas.', 480, 480, 0, TRUE, FALSE, 135.00),
        ('Camila Duarte', 'PRJ-2103', '2', DATE '2026-12-08', TIME '09:00', TIME '18:00', 60, 'TESTING', 'Execução da regressão automatizada do checkout (Cypress) e registro das evidências de teste.', 480, 480, 0, TRUE, FALSE, 115.00),
        ('Beatriz Santos', 'PRJ-2103', '2', DATE '2026-12-09', TIME '09:00', TIME '18:00', 60, 'SUPPORT', 'Triagem e atendimento de chamados N1 do e-commerce, com escalonamento para o N2 quando necessário.', 480, 480, 0, TRUE, FALSE, 90.00),
        ('Marcelo Vieira', 'PRJ-2101', '2', DATE '2026-12-09', TIME '09:00', TIME '18:00', 60, 'CODE_REVIEW', 'Revisão de arquitetura do app, code review das entregas da UG São Paulo e definição de padrões técnicos.', 480, 480, 0, TRUE, FALSE, 200.00)
) AS i(
    colab_nome, cod_proj, cod_ug, dt_trab, hr_ini, hr_fim, pausa_min,
    atividade, descricao, min_trab, min_norm, min_extras,
    faturavel, pago, taxa_hora
)
JOIN app_user u ON u.full_name = i.colab_nome
JOIN timesheet ts ON ts.user_id = u.id AND ts.periodo_inicio = DATE '2026-12-01' AND ts.periodo_fim = DATE '2026-12-31'
JOIN unidade_negocio un ON un.codigo = i.cod_ug
JOIN projeto proj ON proj.codigo = i.cod_proj AND proj.unidade_negocio_id = un.id
LEFT JOIN alocacao_profissional ap ON ap.user_id = u.id AND ap.projeto_id = proj.id AND ap.contrato_id = proj.contrato_id
LEFT JOIN app_user gestor_sys ON gestor_sys.username = 'gestor'
LEFT JOIN app_user gestor_aprov ON gestor_aprov.id = COALESCE(
    NULLIF(u.gestor_id, u.id),
    NULLIF(proj.gestor_id, u.id),
    gestor_sys.id
)
WHERE NOT EXISTS (
    SELECT 1
    FROM timesheet_item ti
    WHERE ti.timesheet_id = ts.id
      AND ti.projeto_id = proj.id
      AND ti.data_trabalho = i.dt_trab
      AND ti.hora_inicio = i.hr_ini
      AND ti.atividade = i.atividade
);

INSERT INTO anexo (
    tarefa_id, kanban_card_id, timesheet_item_id, enviado_por,
    categoria, nome_arquivo, url_armazenamento, mime_type, tamanho_bytes, descricao
)
SELECT
    t.id,
    kc.id,
    NULL,
    u.id,
    'EVIDENCIA',
    'evidencia-homologacao-checkout.png',
    'https://storage.nexosoft.local/evidencias/tst-004-checkout.png',
    'image/png',
    482310,
    'Captura de tela da homologacao do checkout e comprovante de teste'
FROM tarefa t
JOIN projeto proj ON proj.id = t.projeto_id AND proj.codigo = 'PRJ-1101'
LEFT JOIN kanban_card kc ON kc.tarefa_id = t.id
JOIN app_user u ON u.username = 'admin'
WHERE t.codigo = 'TST-004'
  AND NOT EXISTS (
      SELECT 1 FROM anexo a WHERE a.nome_arquivo = 'evidencia-homologacao-checkout.png'
  );

INSERT INTO anexo (
    tarefa_id, kanban_card_id, timesheet_item_id, enviado_por,
    categoria, nome_arquivo, url_armazenamento, mime_type, tamanho_bytes, descricao
)
SELECT
    NULL,
    NULL,
    ti.id,
    u.id,
    'COMPROVANTE',
    'comprovante-pagamento-ana-2026-12-01.pdf',
    'https://storage.nexosoft.local/comprovantes/ana-silva-2026-12-01.pdf',
    'application/pdf',
    194820,
    'Comprovante de pagamento referente ao lancamento de 2026-12-01'
FROM timesheet_item ti
JOIN timesheet ts ON ts.id = ti.timesheet_id
JOIN app_user u_colab ON u_colab.id = ts.user_id AND u_colab.full_name = 'Ana Silva'
JOIN app_user u ON u.username = 'admin'
WHERE ti.data_trabalho = DATE '2026-12-01'
  AND ti.pago = TRUE
  AND NOT EXISTS (
      SELECT 1 FROM anexo a WHERE a.nome_arquivo = 'comprovante-pagamento-ana-2026-12-01.pdf'
  )
LIMIT 1;

INSERT INTO sobreposicao_escopo (
    projeto_origem_id, projeto_destino_id, similaridade_pct,
    entregaveis_compartilhados, horas_economizadas_estimadas, analise_ia, status
)
SELECT
    p_orig.id,
    p_dest.id,
    87.00,
    3,
    160.00,
    'Detectada alta similaridade de escopo (87%) entre fluxos de cobrança recorrente, faturamento e notificações ao cliente. Recomenda-se unificar o módulo compartilhado para evitar retrabalho entre frentes.',
    'DETECTADA'
FROM projeto p_orig
JOIN projeto p_dest ON p_dest.codigo = 'PRJ-2101'
WHERE p_orig.codigo = 'PRJ-1101'
  AND NOT EXISTS (
      SELECT 1
      FROM sobreposicao_escopo s
      WHERE s.projeto_origem_id = p_orig.id
        AND s.projeto_destino_id = p_dest.id
  );

INSERT INTO sobreposicao_escopo (
    projeto_origem_id, projeto_destino_id, similaridade_pct,
    entregaveis_compartilhados, horas_economizadas_estimadas, analise_ia, status
)
SELECT
    p_orig.id,
    p_dest.id,
    74.00,
    2,
    95.00,
    'Sobreposição parcial identificada em componentes de checkout e autenticação de sessão entre iniciativas do portfólio.',
    'EM_ANALISE'
FROM projeto p_orig
JOIN projeto p_dest ON p_dest.codigo = 'PRJ-NEXO-02'
WHERE p_orig.codigo = 'PRJ-1201'
  AND NOT EXISTS (
      SELECT 1
      FROM sobreposicao_escopo s
      WHERE s.projeto_origem_id = p_orig.id
        AND s.projeto_destino_id = p_dest.id
  );

INSERT INTO risco_projeto (
    projeto_id, titulo, impacto, causa_raiz, descricao_causa,
    acao_sugerida, severidade, dias_parado, status
)
SELECT
    p.id,
    v.titulo,
    v.impacto,
    v.causa_raiz,
    v.descricao_causa,
    v.acao_sugerida,
    v.severidade,
    v.dias_parado,
    'ABERTO'
FROM (
    VALUES
        ('PRJ-1302', 'Atraso na homologação e fila de expedição WMS', 'Pode adiar a entrega da sprint e impactar operação logística do cliente', 'DEPENDENCIA_EXTERNA', 'Aguardando validação de janela e retorno externo para homologação', 'Priorizar desbloqueio da homologação e realocar apoio de QA/testes', 'ALTA', 12),
        ('PRJ-1201', 'Falhas recorrentes de timeout e duplicidade no checkout', 'Risco de perda de conversão e aumento de chamados críticos no suporte', 'QUALIDADE_TECNICA', 'Ajustes pendentes no fluxo de pagamento e regressão automatizada', 'Atuar imediatamente nos bugs críticos do checkout antes do fechamento da sprint', 'CRITICA', 5),
        ('PRJ-1102', 'Dependência de janela de integração Pix com parceiro', 'Risco de postergar testes integrados de ponta a ponta', 'DEPENDENCIA_EXTERNA', 'Aguardando confirmação de ambiente/credenciais de homologação', 'Acompanhar retorno com o responsável da conta e manter mocks ativos para testes', 'MEDIA', 4)
) AS v(cod_proj, titulo, impacto, causa_raiz, descricao_causa, acao_sugerida, severidade, dias_parado)
JOIN projeto p ON p.codigo = v.cod_proj
WHERE NOT EXISTS (
    SELECT 1 FROM risco_projeto r WHERE r.projeto_id = p.id AND r.titulo = v.titulo
);

INSERT INTO decisao_executiva (
    unidade_negocio_id, projeto_id, sobreposicao_id, risco_id,
    decidido_por, tipo_decisao, titulo, justificativa, unidades_notificadas
)
SELECT
    NULL,
    p.id,
    NULL,
    NULL,
    u.id,
    'CONSOLIDAR_ESCOPO',
    'Unificar componentes de cobrança e priorizar desbloqueio do checkout',
    'Decisão registrada no radar executivo para reduzir sobreposição de esforço e atacar riscos de maior impacto.',
    TRUE
FROM projeto p
JOIN app_user u ON u.username = 'admin'
WHERE p.codigo = 'PRJ-1101'
  AND NOT EXISTS (
      SELECT 1 FROM decisao_executiva d WHERE d.titulo = 'Unificar componentes de cobrança e priorizar desbloqueio do checkout'
  )
LIMIT 1;