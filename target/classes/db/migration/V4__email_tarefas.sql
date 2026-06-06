-- ====================================================
-- O TAREFEIRO - V4: Email Config + Tarefas + Admin
-- ====================================================

-- ====================================================
-- TABELA: configuracoes_email
-- ====================================================
CREATE TABLE configuracoes_email (
    id                      BIGSERIAL PRIMARY KEY,
    utilizador_id           BIGINT NOT NULL UNIQUE REFERENCES utilizadores(id) ON DELETE CASCADE,
    imap_host               VARCHAR(255),
    imap_port               INTEGER NOT NULL DEFAULT 993,
    usar_ssl                BOOLEAN NOT NULL DEFAULT TRUE,
    imap_username           VARCHAR(255),
    imap_senha              VARCHAR(255),
    pasta_monitorada        VARCHAR(100) NOT NULL DEFAULT 'INBOX',
    smtp_host               VARCHAR(255),
    smtp_port               INTEGER NOT NULL DEFAULT 587,
    smtp_username           VARCHAR(255),
    smtp_senha              VARCHAR(255),
    ativa                   BOOLEAN NOT NULL DEFAULT FALSE,
    intervalo_verificacao_min INTEGER NOT NULL DEFAULT 5,
    ultimo_scan             TIMESTAMP,
    emails_processados      INTEGER NOT NULL DEFAULT 0,
    criado_em               TIMESTAMP NOT NULL DEFAULT NOW(),
    atualizado_em           TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_config_email_utilizador ON configuracoes_email(utilizador_id);
CREATE INDEX idx_config_email_ativa ON configuracoes_email(ativa);

CREATE TRIGGER trg_config_email_atualizado
    BEFORE UPDATE ON configuracoes_email
    FOR EACH ROW EXECUTE FUNCTION atualizar_timestamp();

-- ====================================================
-- TABELA: tarefas
-- ====================================================
CREATE TABLE tarefas (
    id              BIGSERIAL PRIMARY KEY,
    uuid            UUID NOT NULL DEFAULT uuid_generate_v4() UNIQUE,
    utilizador_id   BIGINT NOT NULL REFERENCES utilizadores(id) ON DELETE CASCADE,
    titulo          VARCHAR(300) NOT NULL,
    descricao       TEXT,
    categoria       VARCHAR(50) NOT NULL DEFAULT 'GERAL',
    prioridade      VARCHAR(20) NOT NULL DEFAULT 'MEDIA',
    estado          VARCHAR(30) NOT NULL DEFAULT 'PENDENTE',
    prazo           DATE,
    notas           TEXT,
    criado_em       TIMESTAMP NOT NULL DEFAULT NOW(),
    atualizado_em   TIMESTAMP NOT NULL DEFAULT NOW(),
    concluida_em    TIMESTAMP,
    CONSTRAINT chk_categoria CHECK (categoria IN ('SAUDE','FINANCAS','HABITACAO','DOCUMENTOS','GERAL','TRABALHO')),
    CONSTRAINT chk_prioridade_tarefa CHECK (prioridade IN ('ALTA','MEDIA','BAIXA')),
    CONSTRAINT chk_estado_tarefa CHECK (estado IN ('PENDENTE','EM_PROGRESSO','CONCLUIDA','CANCELADA'))
);

CREATE INDEX idx_tarefas_utilizador ON tarefas(utilizador_id);
CREATE INDEX idx_tarefas_estado ON tarefas(estado);
CREATE INDEX idx_tarefas_categoria ON tarefas(categoria);
CREATE INDEX idx_tarefas_prioridade ON tarefas(prioridade);
CREATE INDEX idx_tarefas_prazo ON tarefas(prazo);

CREATE TRIGGER trg_tarefas_atualizado
    BEFORE UPDATE ON tarefas
    FOR EACH ROW EXECUTE FUNCTION atualizar_timestamp();

-- ====================================================
-- Dados de exemplo para utilizador de teste
-- ====================================================
INSERT INTO tarefas (utilizador_id, titulo, descricao, categoria, prioridade, estado) VALUES
    (2, 'Submeter reembolso médico', 'Reembolso da consulta de oftalmologia do dia 10', 'SAUDE', 'ALTA', 'PENDENTE'),
    (2, 'Organizar extratos bancários de maio', 'Descarregar e categorizar extratos do banco', 'FINANCAS', 'MEDIA', 'PENDENTE'),
    (2, 'Renovar seguro habitação', 'Prazo termina a 30 de junho', 'HABITACAO', 'ALTA', 'PENDENTE'),
    (2, 'Arquivar faturas do IRS', 'Separar todas as faturas dedutíveis de 2025', 'DOCUMENTOS', 'MEDIA', 'EM_PROGRESSO');
