-- ====================================================
-- V6 — Correções gerais
-- Garante integridade e dados de demo funcionais
-- ====================================================

-- Garantir que admin@gmail.com existe com hash correto (admin123)
INSERT INTO utilizadores (nome, email, senha, role, ativo, criado_em, atualizado_em)
VALUES ('Administrador', 'admin@gmail.com',
        '$2a$12$4XMNcHaImwo4GH9blnadLOYmCHYUrua0ZCEMPY/pwBk6yJckX1ZzO',
        'ADMIN', TRUE, NOW(), NOW())
ON CONFLICT (email) DO UPDATE
    SET senha        = '$2a$12$4XMNcHaImwo4GH9blnadLOYmCHYUrua0ZCEMPY/pwBk6yJckX1ZzO',
        role         = 'ADMIN',
        ativo        = TRUE,
        atualizado_em = NOW();

-- Garantir que joao@gmail.com existe com hash correto (user123)
INSERT INTO utilizadores (nome, email, senha, role, ativo, criado_em, atualizado_em)
VALUES ('João Silva', 'joao@gmail.com',
        '$2a$12$hB5xCERRPq5KcrErEW3R.eAc/afxrsGdaG/zDOaImRLwjOQUQUaV2',
        'USER', TRUE, NOW(), NOW())
ON CONFLICT (email) DO UPDATE
    SET senha        = '$2a$12$hB5xCERRPq5KcrErEW3R.eAc/afxrsGdaG/zDOaImRLwjOQUQUaV2',
        ativo        = TRUE,
        atualizado_em = NOW();

-- Corrigir emails antigos se ainda existirem
UPDATE utilizadores SET email = 'admin@gmail.com',
    senha = '$2a$12$4XMNcHaImwo4GH9blnadLOYmCHYUrua0ZCEMPY/pwBk6yJckX1ZzO'
WHERE email = 'admin@tarefeiro.pt';

UPDATE utilizadores SET email = 'joao@gmail.com',
    senha = '$2a$12$hB5xCERRPq5KcrErEW3R.eAc/afxrsGdaG/zDOaImRLwjOQUQUaV2'
WHERE email = 'joao@exemplo.pt';

-- Remover insrsd@gmail.com se existir (utilizador de teste manual)
-- (comentado por segurança — descomenta se quiseres limpar)
-- DELETE FROM utilizadores WHERE email = 'insrsd@gmail.com';
