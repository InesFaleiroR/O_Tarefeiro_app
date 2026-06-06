-- ====================================================
-- V5 — Corrigir utilizadores seed
-- Atualiza emails e senhas para os valores corretos
-- ====================================================

-- Corrigir admin: email e hash de senha (admin123)
UPDATE utilizadores
SET email = 'admin@gmail.com',
    senha = '$2a$12$4XMNcHaImwo4GH9blnadLOYmCHYUrua0ZCEMPY/pwBk6yJckX1ZzO'
WHERE email = 'admin@tarefeiro.pt';

-- Corrigir joao: email e hash de senha (user123)
UPDATE utilizadores
SET email = 'joao@gmail.com',
    senha = '$2a$12$hB5xCERRPq5KcrErEW3R.eAc/afxrsGdaG/zDOaImRLwjOQUQUaV2'
WHERE email = 'joao@exemplo.pt';

-- Garantir que admin@gmail.com existe (caso a linha anterior não tenha encontrado nada)
INSERT INTO utilizadores (nome, email, senha, role, ativo, criado_em, atualizado_em)
VALUES ('Administrador', 'admin@gmail.com',
        '$2a$12$4XMNcHaImwo4GH9blnadLOYmCHYUrua0ZCEMPY/pwBk6yJckX1ZzO',
        'ADMIN', TRUE, NOW(), NOW())
ON CONFLICT (email) DO UPDATE
    SET senha = '$2a$12$4XMNcHaImwo4GH9blnadLOYmCHYUrua0ZCEMPY/pwBk6yJckX1ZzO',
        role  = 'ADMIN',
        ativo = TRUE;

-- Garantir que joao@gmail.com existe
INSERT INTO utilizadores (nome, email, senha, role, ativo, criado_em, atualizado_em)
VALUES ('João Silva', 'joao@gmail.com',
        '$2a$12$hB5xCERRPq5KcrErEW3R.eAc/afxrsGdaG/zDOaImRLwjOQUQUaV2',
        'USER', TRUE, NOW(), NOW())
ON CONFLICT (email) DO UPDATE
    SET senha = '$2a$12$hB5xCERRPq5KcrErEW3R.eAc/afxrsGdaG/zDOaImRLwjOQUQUaV2',
        ativo = TRUE;
