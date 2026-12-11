CREATE EXTENSION IF NOT EXISTS pgcrypto;

CREATE OR REPLACE FUNCTION fn_set_atualizado_em()
RETURNS TRIGGER AS $$
BEGIN
    NEW.atualizado_em = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TABLE unidade_negocio (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    codigo VARCHAR(50) NOT NULL,
    nome VARCHAR(150) NOT NULL,
    cidade_uf VARCHAR(100),
    centro_custo_padrao VARCHAR(50),
    descricao TEXT,
    ativo BOOLEAN NOT NULL DEFAULT TRUE,
    criado_em TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    atualizado_em TIMESTAMPTZ,
    CONSTRAINT uk_unidade_negocio_codigo UNIQUE (codigo),
    CONSTRAINT uk_unidade_negocio_nome UNIQUE (nome)
);

CREATE TABLE equipe (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    unidade_negocio_id UUID NOT NULL,
    codigo VARCHAR(50) NOT NULL,
    nome VARCHAR(150) NOT NULL,
    descricao TEXT,
    ativo BOOLEAN NOT NULL DEFAULT TRUE,
    criado_em TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    atualizado_em TIMESTAMPTZ,
    CONSTRAINT uk_equipe_unidade_codigo UNIQUE (unidade_negocio_id, codigo),
    CONSTRAINT uk_equipe_id_unidade UNIQUE (id, unidade_negocio_id),
    CONSTRAINT fk_equipe_unidade FOREIGN KEY (unidade_negocio_id)
        REFERENCES unidade_negocio (id)
);

CREATE TABLE role (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    role_name VARCHAR(255) NOT NULL,
    description VARCHAR(255),
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT uk_role_role_name UNIQUE (role_name)
);

CREATE TABLE permissao (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    codigo VARCHAR(100) NOT NULL,
    descricao VARCHAR(255),
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT uk_permissao_codigo UNIQUE (codigo)
);

CREATE TABLE app_user (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    username VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL,
    password VARCHAR(255) NOT NULL,
    full_name VARCHAR(255) NOT NULL,
    cargo_funcao VARCHAR(120),
    gestor_id UUID,
    capacidade_semanal_horas NUMERIC(5,2) NOT NULL DEFAULT 40.00,
    taxa_hora_padrao NUMERIC(12,2),
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    mfa_enabled BOOLEAN NOT NULL DEFAULT FALSE,
    totp_secret_encrypted VARCHAR(512),
    mfa_last_accepted_time_step BIGINT,
    criado_em TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    atualizado_em TIMESTAMPTZ,
    CONSTRAINT uk_app_user_username UNIQUE (username),
    CONSTRAINT uk_app_user_email UNIQUE (email),
    CONSTRAINT fk_app_user_gestor FOREIGN KEY (gestor_id)
        REFERENCES app_user (id),
    CONSTRAINT ck_app_user_capacidade CHECK (
        capacidade_semanal_horas > 0
    ),
    CONSTRAINT ck_app_user_taxa_hora CHECK (
        taxa_hora_padrao IS NULL OR taxa_hora_padrao >= 0
    ),
    CONSTRAINT ck_app_user_mfa CHECK (
        mfa_enabled = FALSE
        OR totp_secret_encrypted IS NOT NULL
    ),
    CONSTRAINT ck_app_user_mfa_step CHECK (
        mfa_last_accepted_time_step IS NULL
        OR mfa_last_accepted_time_step >= 0
    )
);

CREATE TABLE user_role (
    user_id UUID NOT NULL,
    role_id UUID NOT NULL,
    CONSTRAINT pk_app_user_role PRIMARY KEY (user_id, role_id),
    CONSTRAINT fk_app_user_role_user FOREIGN KEY (user_id)
        REFERENCES app_user (id) ON DELETE CASCADE,
    CONSTRAINT fk_app_user_role_role FOREIGN KEY (role_id)
        REFERENCES role (id) ON DELETE CASCADE
);

CREATE TABLE role_permissao (
    role_id UUID NOT NULL,
    permissao_id UUID NOT NULL,
    CONSTRAINT pk_role_permissao PRIMARY KEY (role_id, permissao_id),
    CONSTRAINT fk_role_permissao_role FOREIGN KEY (role_id)
        REFERENCES role (id) ON DELETE CASCADE,
    CONSTRAINT fk_role_permissao_permissao FOREIGN KEY (permissao_id)
        REFERENCES permissao (id) ON DELETE CASCADE
);

CREATE TABLE mfa_challenge (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL,
    token_hash VARCHAR(64) NOT NULL,
    challenge_type VARCHAR(16) NOT NULL,
    expires_at TIMESTAMPTZ NOT NULL,
    failed_attempts INTEGER NOT NULL DEFAULT 0,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_mfa_challenge_token_hash UNIQUE (token_hash),
    CONSTRAINT fk_mfa_challenge_user FOREIGN KEY (user_id)
        REFERENCES app_user (id) ON DELETE CASCADE,
    CONSTRAINT ck_mfa_challenge_type CHECK (
        challenge_type IN ('ENROLLMENT', 'LOGIN')
    ),
    CONSTRAINT ck_mfa_challenge_attempts CHECK (
        failed_attempts BETWEEN 0 AND 5
    ),
    CONSTRAINT ck_mfa_challenge_expiry CHECK (
        expires_at > created_at
    )
);

CREATE TABLE user_unidade_negocio (
    user_id UUID NOT NULL,
    unidade_negocio_id UUID NOT NULL,
    gestor_unidade BOOLEAN NOT NULL DEFAULT FALSE,
    CONSTRAINT pk_user_unidade_negocio
        PRIMARY KEY (user_id, unidade_negocio_id),
    CONSTRAINT fk_user_unidade_user FOREIGN KEY (user_id)
        REFERENCES app_user (id) ON DELETE CASCADE,
    CONSTRAINT fk_user_unidade_unidade FOREIGN KEY (unidade_negocio_id)
        REFERENCES unidade_negocio (id) ON DELETE CASCADE
);

CREATE TABLE equipe_membro (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    equipe_id UUID NOT NULL,
    user_id UUID NOT NULL,
    data_entrada DATE NOT NULL DEFAULT CURRENT_DATE,
    data_saida DATE,
    ativo BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT uk_equipe_membro UNIQUE (equipe_id, user_id),
    CONSTRAINT fk_equipe_membro_equipe FOREIGN KEY (equipe_id)
        REFERENCES equipe (id) ON DELETE CASCADE,
    CONSTRAINT fk_equipe_membro_user FOREIGN KEY (user_id)
        REFERENCES app_user (id) ON DELETE CASCADE,
    CONSTRAINT ck_equipe_membro_periodo CHECK (
        data_saida IS NULL OR data_saida >= data_entrada
    ),
    CONSTRAINT ck_equipe_membro_ativo CHECK (
        ativo = FALSE OR data_saida IS NULL
    )
);

CREATE TABLE cliente (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    codigo VARCHAR(50) NOT NULL,
    nome VARCHAR(200) NOT NULL,
    segmento VARCHAR(100),
    documento VARCHAR(30),
    responsavel_conta_id UUID,
    ativo BOOLEAN NOT NULL DEFAULT TRUE,
    criado_em TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_cliente_codigo UNIQUE (codigo),
    CONSTRAINT fk_cliente_responsavel FOREIGN KEY (responsavel_conta_id)
        REFERENCES app_user (id)
);

CREATE TABLE contrato (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    cliente_id UUID NOT NULL,
    codigo VARCHAR(50) NOT NULL,
    nome VARCHAR(200) NOT NULL,
    centro_custo VARCHAR(50),
    modelo_cobranca VARCHAR(30) NOT NULL,
    data_inicio DATE NOT NULL,
    data_fim DATE,
    horas_contratadas NUMERIC(12,2),
    valor_hora NUMERIC(12,2),
    valor_total_orcado NUMERIC(14,2),
    moeda CHAR(3) NOT NULL DEFAULT 'BRL',
    ativo BOOLEAN NOT NULL DEFAULT TRUE,
    criado_em TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_contrato_codigo UNIQUE (codigo),
    CONSTRAINT fk_contrato_cliente FOREIGN KEY (cliente_id)
        REFERENCES cliente (id),
    CONSTRAINT ck_contrato_modelo CHECK (
        modelo_cobranca IN (
            'TIME_MATERIAL',
            'FIXED_PRICE',
            'DEDICATED_TEAM'
        )
    ),
    CONSTRAINT ck_contrato_periodo CHECK (
        data_fim IS NULL OR data_fim >= data_inicio
    ),
    CONSTRAINT ck_contrato_horas CHECK (
        horas_contratadas IS NULL OR horas_contratadas >= 0
    ),
    CONSTRAINT ck_contrato_valor CHECK (
        valor_hora IS NULL OR valor_hora >= 0
    ),
    CONSTRAINT ck_contrato_valor_total CHECK (
        valor_total_orcado IS NULL OR valor_total_orcado >= 0
    ),
    CONSTRAINT ck_contrato_moeda CHECK (
        moeda ~ '^[A-Z]{3}$'
    )
);

CREATE TABLE projeto (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    unidade_negocio_id UUID NOT NULL,
    equipe_id UUID,
    cliente_id UUID,
    contrato_id UUID,
    gestor_id UUID,
    codigo VARCHAR(50) NOT NULL,
    centro_custo VARCHAR(50),
    nome VARCHAR(200) NOT NULL,
    objetivo_estrategico VARCHAR(255),
    descricao TEXT,
    status VARCHAR(30) NOT NULL DEFAULT 'PLANEJADO',
    prioridade VARCHAR(20) NOT NULL DEFAULT 'MEDIA',
    alinhamento_estrategico_pct NUMERIC(5,2) NOT NULL DEFAULT 100.00,
    percentual_conclusao NUMERIC(5,2) NOT NULL DEFAULT 0.00,
    orcamento_previsto NUMERIC(14,2),
    margem_prevista_pct NUMERIC(5,2),
    em_risco BOOLEAN NOT NULL DEFAULT FALSE,
    data_inicio DATE,
    data_previsao DATE,
    data_conclusao DATE,
    ativo BOOLEAN NOT NULL DEFAULT TRUE,
    criado_em TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    atualizado_em TIMESTAMPTZ,
    CONSTRAINT uk_projeto_unidade_codigo
        UNIQUE (unidade_negocio_id, codigo),
    CONSTRAINT uk_projeto_id_unidade
        UNIQUE (id, unidade_negocio_id),
    CONSTRAINT fk_projeto_unidade FOREIGN KEY (unidade_negocio_id)
        REFERENCES unidade_negocio (id),
    CONSTRAINT fk_projeto_equipe_unidade
        FOREIGN KEY (equipe_id, unidade_negocio_id)
        REFERENCES equipe (id, unidade_negocio_id),
    CONSTRAINT fk_projeto_cliente FOREIGN KEY (cliente_id)
        REFERENCES cliente (id),
    CONSTRAINT fk_projeto_contrato FOREIGN KEY (contrato_id)
        REFERENCES contrato (id),
    CONSTRAINT fk_projeto_gestor FOREIGN KEY (gestor_id)
        REFERENCES app_user (id),
    CONSTRAINT ck_projeto_status CHECK (
        status IN (
            'PLANEJADO',
            'EM_ANDAMENTO',
            'PAUSADO',
            'CONCLUIDO',
            'CANCELADO'
        )
    ),
    CONSTRAINT ck_projeto_prioridade CHECK (
        prioridade IN ('BAIXA', 'MEDIA', 'ALTA', 'CRITICA')
    ),
    CONSTRAINT ck_projeto_alinhamento CHECK (
        alinhamento_estrategico_pct BETWEEN 0 AND 100
    ),
    CONSTRAINT ck_projeto_percentual CHECK (
        percentual_conclusao BETWEEN 0 AND 100
    ),
    CONSTRAINT ck_projeto_orcamento CHECK (
        orcamento_previsto IS NULL OR orcamento_previsto >= 0
    ),
    CONSTRAINT ck_projeto_margem CHECK (
        margem_prevista_pct IS NULL
        OR margem_prevista_pct BETWEEN -100 AND 100
    ),
    CONSTRAINT ck_projeto_datas CHECK (
        (
            data_inicio IS NULL
            OR data_previsao IS NULL
            OR data_previsao >= data_inicio
        )
        AND
        (
            data_conclusao IS NULL
            OR data_inicio IS NULL
            OR data_conclusao >= data_inicio
        )
    ),
    CONSTRAINT ck_projeto_conclusao_consistente CHECK (
        (
            status = 'CONCLUIDO'
            AND percentual_conclusao = 100.00
            AND data_conclusao IS NOT NULL
        )
        OR
        (
            status <> 'CONCLUIDO'
            AND data_conclusao IS NULL
        )
    )
);

CREATE TABLE alocacao_profissional (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL,
    contrato_id UUID NOT NULL,
    projeto_id UUID,
    data_inicio DATE NOT NULL,
    data_fim DATE,
    percentual_alocacao NUMERIC(5,2) NOT NULL DEFAULT 100,
    horas_semanais NUMERIC(5,2) NOT NULL DEFAULT 40,
    valor_hora NUMERIC(12,2),
    faturavel BOOLEAN NOT NULL DEFAULT TRUE,
    ativo BOOLEAN NOT NULL DEFAULT TRUE,
    criado_em TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_alocacao_user FOREIGN KEY (user_id)
        REFERENCES app_user (id),
    CONSTRAINT fk_alocacao_contrato FOREIGN KEY (contrato_id)
        REFERENCES contrato (id),
    CONSTRAINT fk_alocacao_projeto FOREIGN KEY (projeto_id)
        REFERENCES projeto (id),
    CONSTRAINT ck_alocacao_percentual CHECK (
        percentual_alocacao BETWEEN 0 AND 100
    ),
    CONSTRAINT ck_alocacao_horas CHECK (
        horas_semanais > 0
    ),
    CONSTRAINT ck_alocacao_periodo CHECK (
        data_fim IS NULL OR data_fim >= data_inicio
    ),
    CONSTRAINT ck_alocacao_valor CHECK (
        valor_hora IS NULL OR valor_hora >= 0
    )
);

CREATE TABLE epico (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    projeto_id UUID NOT NULL,
    codigo VARCHAR(50) NOT NULL,
    nome VARCHAR(200) NOT NULL,
    descricao TEXT,
    ativo BOOLEAN NOT NULL DEFAULT TRUE,
    criado_em TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_epico_projeto_codigo UNIQUE (projeto_id, codigo),
    CONSTRAINT uk_epico_projeto_nome UNIQUE (projeto_id, nome),
    CONSTRAINT uk_epico_id_projeto UNIQUE (id, projeto_id),
    CONSTRAINT fk_epico_projeto FOREIGN KEY (projeto_id)
        REFERENCES projeto (id) ON DELETE CASCADE
);

CREATE TABLE sprint (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    unidade_negocio_id UUID NOT NULL,
    equipe_id UUID,
    nome VARCHAR(100) NOT NULL,
    objetivo TEXT,
    data_inicio DATE,
    data_fim DATE,
    capacidade_pontos INTEGER NOT NULL DEFAULT 0,
    status VARCHAR(30) NOT NULL DEFAULT 'PLANEJADA',
    criado_em TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_sprint_unidade_nome
        UNIQUE (unidade_negocio_id, nome),
    CONSTRAINT uk_sprint_id_unidade
        UNIQUE (id, unidade_negocio_id),
    CONSTRAINT fk_sprint_unidade FOREIGN KEY (unidade_negocio_id)
        REFERENCES unidade_negocio (id),
    CONSTRAINT fk_sprint_equipe_unidade
        FOREIGN KEY (equipe_id, unidade_negocio_id)
        REFERENCES equipe (id, unidade_negocio_id),
    CONSTRAINT ck_sprint_status CHECK (
        status IN (
            'BACKLOG',
            'PLANEJADA',
            'EM_ANDAMENTO',
            'CONCLUIDA',
            'CANCELADA'
        )
    ),
    CONSTRAINT ck_sprint_capacidade CHECK (
        capacidade_pontos >= 0
    ),
    CONSTRAINT ck_sprint_periodo CHECK (
        data_inicio IS NULL
        OR data_fim IS NULL
        OR data_fim >= data_inicio
    )
);

CREATE TABLE integracao (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    unidade_negocio_id UUID,
    equipe_id UUID,
    nome VARCHAR(150) NOT NULL,
    tipo VARCHAR(50) NOT NULL,
    sistema VARCHAR(50) NOT NULL,
    descricao TEXT,
    ativo BOOLEAN NOT NULL DEFAULT TRUE,
    ultima_sincronizacao TIMESTAMPTZ,
    criado_em TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_integracao_id_unidade
        UNIQUE (id, unidade_negocio_id),
    CONSTRAINT fk_integracao_unidade FOREIGN KEY (unidade_negocio_id)
        REFERENCES unidade_negocio (id),
    CONSTRAINT fk_integracao_equipe_unidade
        FOREIGN KEY (equipe_id, unidade_negocio_id)
        REFERENCES equipe (id, unidade_negocio_id),
    CONSTRAINT ck_integracao_equipe_unidade CHECK (
        equipe_id IS NULL OR unidade_negocio_id IS NOT NULL
    )
);

CREATE TABLE sincronizacao (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    integracao_id UUID NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'PENDENTE',
    registros_consultados INTEGER NOT NULL DEFAULT 0,
    registros_importados INTEGER NOT NULL DEFAULT 0,
    registros_atualizados INTEGER NOT NULL DEFAULT 0,
    registros_com_erro INTEGER NOT NULL DEFAULT 0,
    inicio TIMESTAMPTZ,
    fim TIMESTAMPTZ,
    detalhes_erro TEXT,
    criado_em TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_sincronizacao_integracao FOREIGN KEY (integracao_id)
        REFERENCES integracao (id),
    CONSTRAINT ck_sincronizacao_status CHECK (
        status IN ('PENDENTE', 'EM_ANDAMENTO', 'CONCLUIDA', 'ERRO')
    ),
    CONSTRAINT ck_sincronizacao_contadores CHECK (
        registros_consultados >= 0
        AND registros_importados >= 0
        AND registros_atualizados >= 0
        AND registros_com_erro >= 0
    ),
    CONSTRAINT ck_sincronizacao_periodo CHECK (
        inicio IS NULL OR fim IS NULL OR fim >= inicio
    ),
    CONSTRAINT ck_sincronizacao_concluida CHECK (
        status NOT IN ('CONCLUIDA', 'ERRO') OR fim IS NOT NULL
    )
);

CREATE TABLE tarefa (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    projeto_id UUID NOT NULL,
    epico_id UUID,
    sprint_id UUID,
    integracao_id UUID,
    tarefa_predecessora_id UUID,
    codigo VARCHAR(50) NOT NULL,
    wbs VARCHAR(30),
    identificador_externo VARCHAR(150),
    titulo VARCHAR(255) NOT NULL,
    descricao TEXT,
    resumo_ia TEXT,
    status VARCHAR(30) NOT NULL DEFAULT 'BACKLOG',
    tipo VARCHAR(30) NOT NULL DEFAULT 'TASK',
    prioridade VARCHAR(20) NOT NULL DEFAULT 'MEDIA',
    story_points INTEGER,
    estimativa_minutos INTEGER,
    duracao_dias_uteis INTEGER,
    data_inicio DATE,
    data_previsao DATE,
    data_conclusao DATE,
    percentual_conclusao NUMERIC(5,2) NOT NULL DEFAULT 0,
    bloqueada BOOLEAN NOT NULL DEFAULT FALSE,
    motivo_bloqueio TEXT,
    criado_em TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    atualizado_em TIMESTAMPTZ,
    CONSTRAINT uk_tarefa_codigo_projeto UNIQUE (projeto_id, codigo),
    CONSTRAINT uk_tarefa_id_projeto UNIQUE (id, projeto_id),
    CONSTRAINT fk_tarefa_projeto FOREIGN KEY (projeto_id)
        REFERENCES projeto (id) ON DELETE CASCADE,
    CONSTRAINT fk_tarefa_epico_projeto
        FOREIGN KEY (epico_id, projeto_id)
        REFERENCES epico (id, projeto_id),
    CONSTRAINT fk_tarefa_sprint FOREIGN KEY (sprint_id)
        REFERENCES sprint (id),
    CONSTRAINT fk_tarefa_integracao FOREIGN KEY (integracao_id)
        REFERENCES integracao (id),
    CONSTRAINT fk_tarefa_predecessora FOREIGN KEY (tarefa_predecessora_id)
        REFERENCES tarefa (id),
    CONSTRAINT ck_tarefa_auto_dependencia CHECK (
        tarefa_predecessora_id IS NULL
        OR tarefa_predecessora_id <> id
    ),
    CONSTRAINT ck_tarefa_status CHECK (
        status IN (
            'BACKLOG',
            'A_FAZER',
            'EM_ANDAMENTO',
            'EM_REVISAO',
            'BLOQUEADA',
            'CONCLUIDA',
            'CANCELADA'
        )
    ),
    CONSTRAINT ck_tarefa_tipo CHECK (
        tipo IN (
            'TASK',
            'STORY',
            'BUG',
            'FEATURE',
            'SPIKE',
            'SUBTASK',
            'MELHORIA',
            'CHAMADO',
            'SUPORTE'
        )
    ),
    CONSTRAINT ck_tarefa_prioridade CHECK (
        prioridade IN ('BAIXA', 'MEDIA', 'ALTA', 'CRITICA')
    ),
    CONSTRAINT ck_tarefa_estimativa CHECK (
        estimativa_minutos IS NULL OR estimativa_minutos >= 0
    ),
    CONSTRAINT ck_tarefa_duracao CHECK (
        duracao_dias_uteis IS NULL OR duracao_dias_uteis >= 0
    ),
    CONSTRAINT ck_tarefa_story_points CHECK (
        story_points IS NULL OR story_points >= 0
    ),
    CONSTRAINT ck_tarefa_percentual CHECK (
        percentual_conclusao BETWEEN 0 AND 100
    ),
    CONSTRAINT ck_tarefa_datas CHECK (
        (
            data_inicio IS NULL
            OR data_previsao IS NULL
            OR data_previsao >= data_inicio
        )
        AND
        (
            data_conclusao IS NULL
            OR data_inicio IS NULL
            OR data_conclusao >= data_inicio
        )
    ),
    CONSTRAINT ck_tarefa_conclusao_consistente CHECK (
        (
            status = 'CONCLUIDA'
            AND percentual_conclusao = 100
            AND data_conclusao IS NOT NULL
        )
        OR
        (
            status = 'CANCELADA'
            AND data_conclusao IS NULL
        )
        OR
        (
            status NOT IN ('CONCLUIDA', 'CANCELADA')
            AND percentual_conclusao < 100
            AND data_conclusao IS NULL
        )
    ),
    CONSTRAINT ck_tarefa_bloqueio_consistente CHECK (
        (
            bloqueada = FALSE
            AND status <> 'BLOQUEADA'
        )
        OR
        (
            bloqueada = TRUE
            AND status = 'BLOQUEADA'
            AND motivo_bloqueio IS NOT NULL
            AND LENGTH(TRIM(motivo_bloqueio)) > 0
        )
        OR
        (
            bloqueada = TRUE
            AND status IN ('CANCELADA', 'CONCLUIDA')
            AND motivo_bloqueio IS NOT NULL
            AND LENGTH(TRIM(motivo_bloqueio)) > 0
        )
    )
);

CREATE TABLE tarefa_responsavel (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    tarefa_id UUID NOT NULL,
    user_id UUID NOT NULL,
    papel_tarefa VARCHAR(30) NOT NULL DEFAULT 'RESPONSAVEL',
    responsavel_principal BOOLEAN NOT NULL DEFAULT FALSE,
    atribuido_em TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_tarefa_responsavel
        UNIQUE (tarefa_id, user_id, papel_tarefa),
    CONSTRAINT fk_tarefa_responsavel_tarefa FOREIGN KEY (tarefa_id)
        REFERENCES tarefa (id) ON DELETE CASCADE,
    CONSTRAINT fk_tarefa_responsavel_user FOREIGN KEY (user_id)
        REFERENCES app_user (id),
    CONSTRAINT ck_tarefa_responsavel_papel CHECK (
        papel_tarefa IN ('RESPONSAVEL', 'QA_TESTER', 'REVISOR')
    )
);

CREATE TABLE registro_externo (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    integracao_id UUID NOT NULL,
    tipo_registro VARCHAR(50) NOT NULL,
    identificador_externo VARCHAR(150) NOT NULL,
    tarefa_id UUID,
    dados_originais JSONB NOT NULL,
    sincronizado_em TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_registro_externo UNIQUE (
        integracao_id,
        tipo_registro,
        identificador_externo
    ),
    CONSTRAINT fk_registro_externo_integracao FOREIGN KEY (integracao_id)
        REFERENCES integracao (id),
    CONSTRAINT fk_registro_externo_tarefa FOREIGN KEY (tarefa_id)
        REFERENCES tarefa (id)
);

CREATE TABLE kanban_board (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    unidade_negocio_id UUID,
    equipe_id UUID,
    projeto_id UUID,
    codigo VARCHAR(50) NOT NULL,
    nome VARCHAR(150) NOT NULL,
    descricao TEXT,
    tipo VARCHAR(30) NOT NULL DEFAULT 'TEAM',
    ativo BOOLEAN NOT NULL DEFAULT TRUE,
    criado_em TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    atualizado_em TIMESTAMPTZ,
    CONSTRAINT uk_kanban_board_codigo UNIQUE (codigo),
    CONSTRAINT uk_kanban_board_id_unidade UNIQUE (id, unidade_negocio_id),
    CONSTRAINT fk_kanban_board_unidade FOREIGN KEY (unidade_negocio_id)
        REFERENCES unidade_negocio (id),
    CONSTRAINT fk_kanban_board_equipe_unidade
        FOREIGN KEY (equipe_id, unidade_negocio_id)
        REFERENCES equipe (id, unidade_negocio_id),
    CONSTRAINT fk_kanban_board_projeto_unidade
        FOREIGN KEY (projeto_id, unidade_negocio_id)
        REFERENCES projeto (id, unidade_negocio_id),
    CONSTRAINT ck_kanban_board_tipo CHECK (
        tipo IN (
            'TEAM',
            'PROJECT',
            'SPRINT',
            'PERSONAL',
            'QA',
            'TESTER',
            'SUPPORT'
        )
    ),
    CONSTRAINT ck_kanban_board_escopo CHECK (
        unidade_negocio_id IS NOT NULL
        OR equipe_id IS NOT NULL
        OR projeto_id IS NOT NULL
    ),
    CONSTRAINT ck_kanban_board_equipe_unidade CHECK (
        equipe_id IS NULL OR unidade_negocio_id IS NOT NULL
    ),
    CONSTRAINT ck_kanban_board_projeto_unidade_req CHECK (
        projeto_id IS NULL OR unidade_negocio_id IS NOT NULL
    )
);

CREATE TABLE kanban_coluna (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    board_id UUID NOT NULL,
    codigo VARCHAR(50),
    nome VARCHAR(100) NOT NULL,
    categoria VARCHAR(30) NOT NULL,
    tipo_coluna VARCHAR(20) NOT NULL DEFAULT 'TRABALHO',
    posicao INTEGER NOT NULL,
    limite_wip INTEGER,
    descricao TEXT,
    cor VARCHAR(20),
    ativo BOOLEAN NOT NULL DEFAULT TRUE,
    criado_em TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_kanban_coluna_board FOREIGN KEY (board_id)
        REFERENCES kanban_board (id) ON DELETE CASCADE,
    CONSTRAINT uk_kanban_coluna_posicao UNIQUE (board_id, posicao),
    CONSTRAINT uk_kanban_coluna_id_board UNIQUE (id, board_id),
    CONSTRAINT ck_kanban_coluna_categoria CHECK (
        categoria IN (
            'BACKLOG',
            'TODO',
            'IN_PROGRESS',
            'REVIEW',
            'TESTING',
            'BLOCKED',
            'DONE',
            'CANCELLED'
        )
    ),
    CONSTRAINT ck_kanban_coluna_tipo CHECK (
        tipo_coluna IN ('ENTRADA', 'TRABALHO', 'SAIDA')
    ),
    CONSTRAINT ck_kanban_coluna_wip CHECK (
        limite_wip IS NULL OR limite_wip > 0
    ),
    CONSTRAINT ck_kanban_coluna_posicao CHECK (
        posicao >= 0
    )
);

CREATE TABLE kanban_card (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    board_id UUID NOT NULL,
    coluna_id UUID NOT NULL,
    tarefa_id UUID NOT NULL,
    posicao NUMERIC(12,2) NOT NULL DEFAULT 1,
    data_entrada_coluna TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    criado_em TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    atualizado_em TIMESTAMPTZ,
    CONSTRAINT fk_kanban_card_board FOREIGN KEY (board_id)
        REFERENCES kanban_board (id) ON DELETE CASCADE,
    CONSTRAINT fk_kanban_card_coluna
        FOREIGN KEY (coluna_id, board_id)
        REFERENCES kanban_coluna (id, board_id),
    CONSTRAINT fk_kanban_card_tarefa FOREIGN KEY (tarefa_id)
        REFERENCES tarefa (id) ON DELETE CASCADE,
    CONSTRAINT uk_kanban_card_tarefa UNIQUE (board_id, tarefa_id),
    CONSTRAINT ck_kanban_card_posicao CHECK (
        posicao >= 0
    )
);

CREATE TABLE kanban_card_historico (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    card_id UUID NOT NULL,
    coluna_origem_id UUID,
    coluna_destino_id UUID NOT NULL,
    usuario_id UUID NOT NULL,
    movimentado_em TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    tempo_na_coluna_minutos INTEGER,
    CONSTRAINT fk_card_historico_card FOREIGN KEY (card_id)
        REFERENCES kanban_card (id) ON DELETE CASCADE,
    CONSTRAINT fk_card_historico_origem FOREIGN KEY (coluna_origem_id)
        REFERENCES kanban_coluna (id),
    CONSTRAINT fk_card_historico_destino FOREIGN KEY (coluna_destino_id)
        REFERENCES kanban_coluna (id),
    CONSTRAINT fk_card_historico_usuario FOREIGN KEY (usuario_id)
        REFERENCES app_user (id),
    CONSTRAINT ck_card_historico_tempo CHECK (
        tempo_na_coluna_minutos IS NULL
        OR tempo_na_coluna_minutos >= 0
    ),
    CONSTRAINT ck_card_historico_colunas CHECK (
        coluna_origem_id IS NULL
        OR coluna_origem_id <> coluna_destino_id
    )
);

CREATE TABLE kanban_card_comentario (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    card_id UUID NOT NULL,
    user_id UUID NOT NULL,
    comentario TEXT NOT NULL,
    criado_em TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_card_comentario_card FOREIGN KEY (card_id)
        REFERENCES kanban_card (id) ON DELETE CASCADE,
    CONSTRAINT fk_card_comentario_user FOREIGN KEY (user_id)
        REFERENCES app_user (id),
    CONSTRAINT ck_card_comentario_texto CHECK (
        LENGTH(TRIM(comentario)) > 0
    )
);

CREATE TABLE kanban_card_label (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    board_id UUID NOT NULL,
    nome VARCHAR(80) NOT NULL,
    cor VARCHAR(20),
    CONSTRAINT fk_card_label_board FOREIGN KEY (board_id)
        REFERENCES kanban_board (id) ON DELETE CASCADE,
    CONSTRAINT uk_card_label_nome UNIQUE (board_id, nome)
);

CREATE TABLE kanban_card_label_rel (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    card_id UUID NOT NULL,
    label_id UUID NOT NULL,
    CONSTRAINT uk_kanban_card_label UNIQUE (card_id, label_id),
    CONSTRAINT fk_card_label_rel_card FOREIGN KEY (card_id)
        REFERENCES kanban_card (id) ON DELETE CASCADE,
    CONSTRAINT fk_card_label_rel_label FOREIGN KEY (label_id)
        REFERENCES kanban_card_label (id) ON DELETE CASCADE
);

CREATE TABLE timer_sessao (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL,
    tarefa_id UUID NOT NULL,
    iniciado_em TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    finalizado_em TIMESTAMPTZ,
    segundos_trabalhados INTEGER NOT NULL DEFAULT 0,
    status VARCHAR(20) NOT NULL DEFAULT 'RUNNING',
    descricao TEXT,
    criado_em TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_timer_user FOREIGN KEY (user_id)
        REFERENCES app_user (id),
    CONSTRAINT fk_timer_tarefa FOREIGN KEY (tarefa_id)
        REFERENCES tarefa (id),
    CONSTRAINT ck_timer_status CHECK (
        status IN ('RUNNING', 'PAUSED', 'STOPPED')
    ),
    CONSTRAINT ck_timer_segundos CHECK (
        segundos_trabalhados >= 0
    ),
    CONSTRAINT ck_timer_finalizacao CHECK (
        (
            status IN ('RUNNING', 'PAUSED')
            AND finalizado_em IS NULL
        )
        OR
        (
            status = 'STOPPED'
            AND finalizado_em IS NOT NULL
            AND finalizado_em >= iniciado_em
        )
    )
);

CREATE TABLE timer_pausa (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    timer_sessao_id UUID NOT NULL,
    inicio TIMESTAMPTZ NOT NULL,
    fim TIMESTAMPTZ,
    CONSTRAINT fk_timer_pausa_sessao FOREIGN KEY (timer_sessao_id)
        REFERENCES timer_sessao (id) ON DELETE CASCADE,
    CONSTRAINT ck_timer_pausa_periodo CHECK (
        fim IS NULL OR fim > inicio
    )
);

CREATE TABLE timesheet (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL,
    periodo_inicio DATE NOT NULL,
    periodo_fim DATE NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'DRAFT',
    submetido_em TIMESTAMPTZ,
    aprovado_por UUID,
    aprovado_em TIMESTAMPTZ,
    observacao_aprovacao TEXT,
    criado_em TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    atualizado_em TIMESTAMPTZ,
    CONSTRAINT fk_timesheet_user FOREIGN KEY (user_id)
        REFERENCES app_user (id),
    CONSTRAINT fk_timesheet_aprovador FOREIGN KEY (aprovado_por)
        REFERENCES app_user (id),
    CONSTRAINT uk_timesheet_periodo
        UNIQUE (user_id, periodo_inicio, periodo_fim),
    CONSTRAINT ck_timesheet_periodo CHECK (
        periodo_fim >= periodo_inicio
    ),
    CONSTRAINT ck_timesheet_status CHECK (
        status IN ('DRAFT', 'SUBMITTED', 'APPROVED', 'REJECTED')
    ),
    CONSTRAINT ck_timesheet_submissao CHECK (
        status = 'DRAFT' OR submetido_em IS NOT NULL
    ),
    CONSTRAINT ck_timesheet_aprovacao CHECK (
        (
            status = 'APPROVED'
            AND aprovado_por IS NOT NULL
            AND aprovado_em IS NOT NULL
        )
        OR
        (
            status <> 'APPROVED'
            AND aprovado_em IS NULL
        )
    )
);

CREATE TABLE timesheet_item (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    timesheet_id UUID NOT NULL,
    tarefa_id UUID,
    projeto_id UUID,
    contrato_id UUID,
    alocacao_id UUID,
    unidade_negocio_id UUID NOT NULL,
    timer_sessao_id UUID,
    data_trabalho DATE NOT NULL,
    hora_inicio TIME,
    hora_fim TIME,
    pausa_minutos INTEGER NOT NULL DEFAULT 0,
    atividade VARCHAR(30) NOT NULL DEFAULT 'DEVELOPMENT',
    tipo_jornada VARCHAR(20) NOT NULL DEFAULT 'NORMAL',
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    descricao TEXT NOT NULL,
    observacoes TEXT,
    minutos_trabalhados INTEGER NOT NULL,
    minutos_normais INTEGER NOT NULL DEFAULT 0,
    minutos_extras INTEGER NOT NULL DEFAULT 0,
    faturavel BOOLEAN NOT NULL DEFAULT TRUE,
    pago BOOLEAN NOT NULL DEFAULT FALSE,
    aprovado BOOLEAN NOT NULL DEFAULT FALSE,
    aprovado_por UUID,
    aprovado_em TIMESTAMPTZ,
    taxa_hora_aplicada NUMERIC(12,2),
    valor_billable NUMERIC(14,2) GENERATED ALWAYS AS (
        CASE
            WHEN faturavel AND taxa_hora_aplicada IS NOT NULL
            THEN ROUND(
                (minutos_trabalhados / 60.0) * taxa_hora_aplicada,
                2
            )
            ELSE 0
        END
    ) STORED,
    criado_em TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_timesheet_item_timesheet FOREIGN KEY (timesheet_id)
        REFERENCES timesheet (id) ON DELETE CASCADE,
    CONSTRAINT fk_timesheet_item_tarefa FOREIGN KEY (tarefa_id)
        REFERENCES tarefa (id),
    CONSTRAINT fk_timesheet_item_projeto_unidade
        FOREIGN KEY (projeto_id, unidade_negocio_id)
        REFERENCES projeto (id, unidade_negocio_id),
    CONSTRAINT fk_timesheet_item_contrato FOREIGN KEY (contrato_id)
        REFERENCES contrato (id),
    CONSTRAINT fk_timesheet_item_alocacao FOREIGN KEY (alocacao_id)
        REFERENCES alocacao_profissional (id),
    CONSTRAINT fk_timesheet_item_unidade FOREIGN KEY (unidade_negocio_id)
        REFERENCES unidade_negocio (id),
    CONSTRAINT fk_timesheet_item_timer FOREIGN KEY (timer_sessao_id)
        REFERENCES timer_sessao (id),
    CONSTRAINT fk_timesheet_item_aprovador FOREIGN KEY (aprovado_por)
        REFERENCES app_user (id),
    CONSTRAINT ck_timesheet_item_minutos CHECK (
        minutos_trabalhados > 0
        AND minutos_normais >= 0
        AND minutos_extras >= 0
        AND (minutos_normais + minutos_extras) = minutos_trabalhados
    ),
    CONSTRAINT ck_timesheet_item_pausa CHECK (
        pausa_minutos >= 0
        AND pausa_minutos < minutos_trabalhados
    ),
    CONSTRAINT ck_timesheet_item_horario CHECK (
        hora_inicio IS NULL
        OR hora_fim IS NULL
        OR hora_fim > hora_inicio
    ),
    CONSTRAINT ck_timesheet_item_atividade CHECK (
        atividade IN (
            'DEVELOPMENT',
            'MEETING',
            'CODE_REVIEW',
            'TESTING',
            'SUPPORT',
            'RESEARCH',
            'PLANNING',
            'TRAINING',
            'OTHER'
        )
    ),
    CONSTRAINT ck_timesheet_item_jornada CHECK (
        tipo_jornada IN ('NORMAL', 'HORA_EXTRA', 'PLANTAO')
    ),
    CONSTRAINT ck_timesheet_item_status CHECK (
        status IN ('PENDING', 'APPROVED', 'REJECTED', 'PAID')
    ),
    CONSTRAINT ck_timesheet_item_aprovacao CHECK (
        (
            aprovado = TRUE
            AND aprovado_por IS NOT NULL
            AND aprovado_em IS NOT NULL
        )
        OR
        (
            aprovado = FALSE
            AND aprovado_em IS NULL
        )
    ),
    CONSTRAINT ck_timesheet_item_pagamento CHECK (
        pago = FALSE
        OR (aprovado = TRUE AND faturavel = TRUE)
    ),
    CONSTRAINT ck_timesheet_item_taxa CHECK (
        taxa_hora_aplicada IS NULL
        OR taxa_hora_aplicada >= 0
    ),
    CONSTRAINT ck_timesheet_item_descricao CHECK (
        LENGTH(TRIM(descricao)) > 0
    )
);

CREATE TABLE anexo (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    tarefa_id UUID REFERENCES tarefa (id) ON DELETE CASCADE,
    kanban_card_id UUID REFERENCES kanban_card (id) ON DELETE SET NULL,
    timesheet_item_id UUID REFERENCES timesheet_item (id) ON DELETE SET NULL,
    enviado_por UUID NOT NULL REFERENCES app_user (id),
    categoria VARCHAR(40) NOT NULL DEFAULT 'EVIDENCIA',
    nome_arquivo VARCHAR(255) NOT NULL,
    url_armazenamento TEXT NOT NULL,
    mime_type VARCHAR(120),
    tamanho_bytes BIGINT,
    descricao TEXT,
    criado_em TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT ck_anexo_tamanho CHECK (
        tamanho_bytes IS NULL OR tamanho_bytes >= 0
    ),
    CONSTRAINT ck_anexo_referencia CHECK (
        tarefa_id IS NOT NULL
        OR kanban_card_id IS NOT NULL
        OR timesheet_item_id IS NOT NULL
    )
);

CREATE TABLE sobreposicao_escopo (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    projeto_origem_id UUID NOT NULL,
    projeto_destino_id UUID NOT NULL,
    similaridade_pct NUMERIC(5,2) NOT NULL,
    entregaveis_compartilhados INTEGER NOT NULL DEFAULT 0,
    horas_economizadas_estimadas NUMERIC(10,2),
    analise_ia TEXT NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'DETECTADA',
    detectado_em TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_sobreposicao_origem FOREIGN KEY (projeto_origem_id)
        REFERENCES projeto (id) ON DELETE CASCADE,
    CONSTRAINT fk_sobreposicao_destino FOREIGN KEY (projeto_destino_id)
        REFERENCES projeto (id) ON DELETE CASCADE,
    CONSTRAINT ck_sobreposicao_projetos_distintos CHECK (
        projeto_origem_id <> projeto_destino_id
    ),
    CONSTRAINT ck_sobreposicao_similaridade CHECK (
        similaridade_pct BETWEEN 0 AND 100
    ),
    CONSTRAINT ck_sobreposicao_entregaveis CHECK (
        entregaveis_compartilhados >= 0
    ),
    CONSTRAINT ck_sobreposicao_horas CHECK (
        horas_economizadas_estimadas IS NULL
        OR horas_economizadas_estimadas >= 0
    ),
    CONSTRAINT ck_sobreposicao_status CHECK (
        status IN (
            'DETECTADA',
            'EM_ANALISE',
            'CONSOLIDADA',
            'DESCARTADA'
        )
    )
);

CREATE TABLE risco_projeto (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    projeto_id UUID NOT NULL,
    titulo VARCHAR(200) NOT NULL,
    impacto TEXT NOT NULL,
    causa_raiz VARCHAR(50) NOT NULL,
    descricao_causa TEXT,
    acao_sugerida TEXT NOT NULL,
    severidade VARCHAR(20) NOT NULL DEFAULT 'MEDIA',
    dias_parado INTEGER NOT NULL DEFAULT 0,
    status VARCHAR(30) NOT NULL DEFAULT 'ABERTO',
    identificado_em TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    resolvido_em TIMESTAMPTZ,
    CONSTRAINT fk_risco_projeto FOREIGN KEY (projeto_id)
        REFERENCES projeto (id) ON DELETE CASCADE,
    CONSTRAINT ck_risco_severidade CHECK (
        severidade IN ('BAIXA', 'MEDIA', 'ALTA', 'CRITICA')
    ),
    CONSTRAINT ck_risco_status CHECK (
        status IN ('ABERTO', 'MITIGANDO', 'RESOLVIDO', 'ACEITO')
    ),
    CONSTRAINT ck_risco_dias_parado CHECK (
        dias_parado >= 0
    ),
    CONSTRAINT ck_risco_resolucao CHECK (
        (
            status = 'RESOLVIDO'
            AND resolvido_em IS NOT NULL
        )
        OR
        (
            status <> 'RESOLVIDO'
            AND resolvido_em IS NULL
        )
    )
);

CREATE TABLE decisao_executiva (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    unidade_negocio_id UUID,
    projeto_id UUID,
    sobreposicao_id UUID,
    risco_id UUID,
    decidido_por UUID NOT NULL,
    tipo_decisao VARCHAR(40) NOT NULL,
    titulo VARCHAR(200) NOT NULL,
    justificativa TEXT,
    unidades_notificadas BOOLEAN NOT NULL DEFAULT FALSE,
    decidido_em TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_decisao_unidade FOREIGN KEY (unidade_negocio_id)
        REFERENCES unidade_negocio (id),
    CONSTRAINT fk_decisao_projeto FOREIGN KEY (projeto_id)
        REFERENCES projeto (id),
    CONSTRAINT fk_decisao_sobreposicao FOREIGN KEY (sobreposicao_id)
        REFERENCES sobreposicao_escopo (id),
    CONSTRAINT fk_decisao_risco FOREIGN KEY (risco_id)
        REFERENCES risco_projeto (id),
    CONSTRAINT fk_decisao_usuario FOREIGN KEY (decidido_por)
        REFERENCES app_user (id),
    CONSTRAINT ck_decisao_escopo CHECK (
        num_nonnulls(
            unidade_negocio_id,
            projeto_id,
            sobreposicao_id,
            risco_id
        ) = 1
    )
);

CREATE UNIQUE INDEX uk_timer_usuario_ativo
    ON timer_sessao (user_id)
    WHERE status IN ('RUNNING', 'PAUSED');

CREATE UNIQUE INDEX uk_tarefa_responsavel_principal
    ON tarefa_responsavel (tarefa_id)
    WHERE responsavel_principal = TRUE;

CREATE INDEX idx_user_role_role_id
    ON user_role (role_id);

CREATE INDEX idx_role_permissao_permissao_id
    ON role_permissao (permissao_id);

CREATE INDEX idx_user_unidade_negocio_unidade_id
    ON user_unidade_negocio (unidade_negocio_id);

CREATE INDEX idx_app_user_gestor
    ON app_user (gestor_id);

CREATE INDEX idx_mfa_challenge_user_expiry
    ON mfa_challenge (user_id, expires_at);

CREATE INDEX idx_equipe_membro_user
    ON equipe_membro (user_id);

CREATE INDEX idx_projeto_equipe
    ON projeto (equipe_id);

CREATE INDEX idx_projeto_cliente
    ON projeto (cliente_id);

CREATE INDEX idx_projeto_contrato
    ON projeto (contrato_id);

CREATE INDEX idx_projeto_gestor
    ON projeto (gestor_id);

CREATE INDEX idx_tarefa_epico
    ON tarefa (epico_id);

CREATE INDEX idx_tarefa_sprint
    ON tarefa (sprint_id);

CREATE INDEX idx_tarefa_integracao
    ON tarefa (integracao_id);

CREATE INDEX idx_tarefa_predecessora
    ON tarefa (tarefa_predecessora_id);

CREATE INDEX idx_tarefa_responsavel_user
    ON tarefa_responsavel (user_id);

CREATE INDEX idx_kanban_board_unidade
    ON kanban_board (unidade_negocio_id);

CREATE INDEX idx_kanban_board_equipe
    ON kanban_board (equipe_id);

CREATE INDEX idx_kanban_board_projeto
    ON kanban_board (projeto_id);

CREATE INDEX idx_kanban_card_coluna
    ON kanban_card (coluna_id);

CREATE INDEX idx_kanban_card_tarefa
    ON kanban_card (tarefa_id);

CREATE INDEX idx_kanban_card_historico_card
    ON kanban_card_historico (card_id);

CREATE INDEX idx_timer_sessao_tarefa
    ON timer_sessao (tarefa_id);

CREATE INDEX idx_timer_pausa_sessao
    ON timer_pausa (timer_sessao_id);

CREATE INDEX idx_timesheet_user
    ON timesheet (user_id);

CREATE INDEX idx_timesheet_status
    ON timesheet (status);

CREATE INDEX idx_timesheet_item_data
    ON timesheet_item (data_trabalho);

CREATE INDEX idx_timesheet_item_projeto
    ON timesheet_item (projeto_id);

CREATE INDEX idx_timesheet_item_contrato
    ON timesheet_item (contrato_id);

CREATE INDEX idx_timesheet_item_alocacao
    ON timesheet_item (alocacao_id);

CREATE INDEX idx_timesheet_item_unidade
    ON timesheet_item (unidade_negocio_id);

CREATE INDEX idx_timesheet_item_timer
    ON timesheet_item (timer_sessao_id);

CREATE INDEX idx_anexo_tarefa
    ON anexo (tarefa_id);

CREATE INDEX idx_anexo_card
    ON anexo (kanban_card_id);

CREATE INDEX idx_anexo_timesheet_item
    ON anexo (timesheet_item_id);

CREATE INDEX idx_contrato_cliente
    ON contrato (cliente_id);

CREATE INDEX idx_alocacao_user
    ON alocacao_profissional (user_id);

CREATE INDEX idx_alocacao_contrato
    ON alocacao_profissional (contrato_id);

CREATE INDEX idx_alocacao_projeto
    ON alocacao_profissional (projeto_id);

CREATE INDEX idx_sincronizacao_integracao
    ON sincronizacao (integracao_id);

CREATE INDEX idx_registro_externo_tarefa
    ON registro_externo (tarefa_id);

CREATE INDEX idx_sobreposicao_origem
    ON sobreposicao_escopo (projeto_origem_id);

CREATE INDEX idx_sobreposicao_destino
    ON sobreposicao_escopo (projeto_destino_id);

CREATE INDEX idx_risco_projeto
    ON risco_projeto (projeto_id);

CREATE INDEX idx_decisao_unidade
    ON decisao_executiva (unidade_negocio_id);

CREATE INDEX idx_decisao_projeto
    ON decisao_executiva (projeto_id);

CREATE INDEX idx_decisao_usuario
    ON decisao_executiva (decidido_por);

CREATE TABLE audit_log (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    actor_user_id UUID,
    actor_username VARCHAR(255) NOT NULL,
    action VARCHAR(100) NOT NULL,
    http_method VARCHAR(10),
    request_path VARCHAR(512),
    response_status INTEGER,
    ip_address INET,
    user_agent VARCHAR(1000),
    correlation_id VARCHAR(100),
    duration_ms BIGINT,
    success BOOLEAN NOT NULL DEFAULT TRUE,
    error_message TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_audit_log_user
        FOREIGN KEY (actor_user_id)
        REFERENCES app_user (id)
        ON DELETE SET NULL,
    CONSTRAINT ck_audit_log_response_status
        CHECK (
            response_status IS NULL
            OR response_status BETWEEN 100 AND 599
        ),
    CONSTRAINT ck_audit_log_duration
        CHECK (
            duration_ms IS NULL OR duration_ms >= 0
        )
);

CREATE TABLE audit_entity_change (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    audit_log_id UUID NOT NULL,
    entity_name VARCHAR(150) NOT NULL,
    entity_id VARCHAR(100) NOT NULL,
    operation VARCHAR(20) NOT NULL,
    old_values JSONB,
    new_values JSONB,
    changed_fields TEXT[],
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_audit_entity_change_log
        FOREIGN KEY (audit_log_id)
        REFERENCES audit_log (id),
    CONSTRAINT ck_audit_entity_change_operation
        CHECK (operation IN ('INSERT', 'UPDATE', 'DELETE')),
    CONSTRAINT ck_audit_entity_change_values
        CHECK (
            (
                operation = 'INSERT'
                AND old_values IS NULL
            )
            OR
            (
                operation = 'UPDATE'
                AND old_values IS NOT NULL
                AND new_values IS NOT NULL
            )
            OR
            (
                operation = 'DELETE'
                AND new_values IS NULL
            )
        )
);

CREATE TABLE audit_event (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    actor_user_id UUID,
    audit_log_id UUID,
    event_type VARCHAR(100) NOT NULL,
    category VARCHAR(50) NOT NULL,
    severity VARCHAR(20) NOT NULL DEFAULT 'INFO',
    description TEXT,
    metadata JSONB,
    source VARCHAR(100),
    correlation_id VARCHAR(100),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_audit_event_user
        FOREIGN KEY (actor_user_id)
        REFERENCES app_user (id)
        ON DELETE SET NULL,
    CONSTRAINT fk_audit_event_log
        FOREIGN KEY (audit_log_id)
        REFERENCES audit_log (id),
    CONSTRAINT ck_audit_event_category
        CHECK (
            category IN (
                'AUTHENTICATION',
                'AUTHORIZATION',
                'SECURITY',
                'BUSINESS',
                'SYSTEM',
                'INTEGRATION',
                'DATA'
            )
        ),
    CONSTRAINT ck_audit_event_severity
        CHECK (
            severity IN (
                'DEBUG',
                'INFO',
                'WARNING',
                'ERROR',
                'CRITICAL'
            )
        )
);

CREATE INDEX idx_audit_log_created_at
    ON audit_log (created_at DESC);

CREATE INDEX idx_audit_log_actor_user
    ON audit_log (actor_user_id);

CREATE INDEX idx_audit_log_actor_username
    ON audit_log (actor_username);

CREATE INDEX idx_audit_log_action
    ON audit_log (action);

CREATE INDEX idx_audit_log_correlation
    ON audit_log (correlation_id);

CREATE INDEX idx_audit_entity_change_log
    ON audit_entity_change (audit_log_id);

CREATE INDEX idx_audit_entity_change_entity
    ON audit_entity_change (entity_name, entity_id);

CREATE INDEX idx_audit_entity_change_created
    ON audit_entity_change (created_at DESC);

CREATE INDEX idx_audit_event_user
    ON audit_event (actor_user_id);

CREATE INDEX idx_audit_event_type
    ON audit_event (event_type);

CREATE INDEX idx_audit_event_category_severity
    ON audit_event (category, severity);

CREATE INDEX idx_audit_event_created
    ON audit_event (created_at DESC);

CREATE INDEX idx_audit_event_correlation
    ON audit_event (correlation_id);

CREATE TRIGGER trg_unidade_negocio_atualizado_em
    BEFORE UPDATE ON unidade_negocio
    FOR EACH ROW
    EXECUTE FUNCTION fn_set_atualizado_em();

CREATE TRIGGER trg_equipe_atualizado_em
    BEFORE UPDATE ON equipe
    FOR EACH ROW
    EXECUTE FUNCTION fn_set_atualizado_em();

CREATE TRIGGER trg_app_user_atualizado_em
    BEFORE UPDATE ON app_user
    FOR EACH ROW
    EXECUTE FUNCTION fn_set_atualizado_em();

CREATE TRIGGER trg_projeto_atualizado_em
    BEFORE UPDATE ON projeto
    FOR EACH ROW
    EXECUTE FUNCTION fn_set_atualizado_em();

CREATE TRIGGER trg_tarefa_atualizado_em
    BEFORE UPDATE ON tarefa
    FOR EACH ROW
    EXECUTE FUNCTION fn_set_atualizado_em();

CREATE TRIGGER trg_kanban_board_atualizado_em
    BEFORE UPDATE ON kanban_board
    FOR EACH ROW
    EXECUTE FUNCTION fn_set_atualizado_em();

CREATE TRIGGER trg_kanban_card_atualizado_em
    BEFORE UPDATE ON kanban_card
    FOR EACH ROW
    EXECUTE FUNCTION fn_set_atualizado_em();

CREATE TRIGGER trg_timesheet_atualizado_em
    BEFORE UPDATE ON timesheet
    FOR EACH ROW
    EXECUTE FUNCTION fn_set_atualizado_em();