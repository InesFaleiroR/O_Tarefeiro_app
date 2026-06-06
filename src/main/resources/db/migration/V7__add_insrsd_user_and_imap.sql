-- ====================================================
-- V7 — Adicionar utilizador insrsd@gmail.com (ADMIN)
--      + pré-configurar servidores IMAP/SMTP Gmail
-- ====================================================

-- 1. Criar/atualizar utilizador insrsd@gmail.com
--    Senha inicial: tarefeiro2025
--    (alterar em /utilizadores/perfil após o primeiro login)
INSERT INTO utilizadores (nome, email, senha, role, ativo, criado_em, atualizado_em)
VALUES (
    'Inês Rosado',
    'insrsd@gmail.com',
    '$2a$12$EBlci7CfXyPrdcCz4ST4Vu9Zu4R/ifvNTMIDKctmCzJAqRvOx848.',
    'ADMIN',
    TRUE,
    NOW(),
    NOW()
)
ON CONFLICT (email) DO UPDATE
    SET nome          = 'Inês Rosado',
        senha         = '$2a$12$EBlci7CfXyPrdcCz4ST4Vu9Zu4R/ifvNTMIDKctmCzJAqRvOx848.',
        role          = 'ADMIN',
        ativo         = TRUE,
        atualizado_em = NOW();

-- 2. Pré-configurar os servidores IMAP/SMTP para Gmail
--    IMPORTANTE: imap_senha e smtp_senha ficam em branco.
--    Tens de preencher a tua palavra-passe de aplicação Gmail em /email/configurar
--    (Google Account → Segurança → Verificação 2 passos → Palavras-passe de aplicação)
INSERT INTO configuracoes_email (
    utilizador_id,
    imap_host,
    imap_port,
    usar_ssl,
    imap_username,
    imap_senha,
    pasta_monitorada,
    smtp_host,
    smtp_port,
    smtp_username,
    smtp_senha,
    ativa,
    intervalo_verificacao_min,
    emails_processados,
    criado_em,
    atualizado_em
)
SELECT
    u.id,
    'imap.gmail.com',
    993,
    TRUE,
    'insrsd@gmail.com',
    '',
    'INBOX',
    'smtp.gmail.com',
    587,
    'insrsd@gmail.com',
    '',
    FALSE,
    5,
    0,
    NOW(),
    NOW()
FROM utilizadores u
WHERE u.email = 'insrsd@gmail.com'
ON CONFLICT (utilizador_id) DO UPDATE
    SET imap_host             = 'imap.gmail.com',
        imap_port             = 993,
        usar_ssl              = TRUE,
        imap_username         = 'insrsd@gmail.com',
        pasta_monitorada      = 'INBOX',
        smtp_host             = 'smtp.gmail.com',
        smtp_port             = 587,
        smtp_username         = 'insrsd@gmail.com',
        atualizado_em         = NOW();
