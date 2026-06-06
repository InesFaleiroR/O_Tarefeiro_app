# 🗄️ Base de Dados — O Tarefeiro v1.1

## ≽^•⩊•^≼ Visão Geral

A base de dados é **PostgreSQL 15+** gerida automaticamente pelo **Flyway**.
Não precisas de correr SQL manualmente — na primeira execução, o Flyway aplica todas as migrações em sequência.

```
PostgreSQL 15+
    └─ Base: tarefeiro_db
           ├─ utilizadores
           ├─ tarefas
           ├─ regras_automacao
           ├─ eventos
           ├─ execucoes_acao
           ├─ notificacoes
           ├─ configuracoes_email
           ├─ resumos_ia
           ├─ persistent_logins          ← Remember-Me
           └─ v_dashboard_utilizador     ← View agregada
```

---

## （＾ω＾） Migrações Flyway

| Versão | Ficheiro                            | O que faz                                                        |
|--------|-------------------------------------|------------------------------------------------------------------|
| V1     | `V1__init_schema.sql`               | Cria todas as tabelas + índices base + view do dashboard         |
| V2     | `V2__seed_data.sql`                 | Dados de teste: 3 utilizadores, regras, eventos de exemplo       |
| V3     | `V3__persistent_logins.sql`         | Tabela para Remember-Me persistente                              |
| V4     | `V4__email_tarefas.sql`             | Suporte a configuração IMAP + campos adicionais em tarefas       |
| V5     | `V5__fix_seed_users.sql`            | Corrige utilizadores seed (senhas BCrypt corretas)               |
| V6     | `V6__fix_all.sql`                   | Fix geral de schema e constraints                                |
| V7     | `V7__add_insrsd_user_and_imap.sql`  | Adiciona utilizador `insrsd@gmail.com` + config IMAP             |
| V8     | `V8__fix_event_conditions.sql`      | Fix condição REUNIAO→REUNIAO_AGENDADA + 3 índices de performance |

> ⸜( ˙˘˙)⸝ Se precisares de recriar tudo do zero:
> ```sql
> DROP SCHEMA public CASCADE; CREATE SCHEMA public;
> ```
> Depois reinicia a app — o Flyway recria tudo automaticamente.

---

## ┐('～` )┌ Tabelas

### `utilizadores`
Utilizadores da aplicação. Suporte a roles USER/ADMIN.

```sql
id              BIGSERIAL PRIMARY KEY
uuid            UUID UNIQUE NOT NULL
nome            VARCHAR(100) NOT NULL
email           VARCHAR(150) UNIQUE NOT NULL
senha_hash      VARCHAR(255) NOT NULL        -- BCrypt strength 12
role            VARCHAR(20) DEFAULT 'USER'   -- USER | ADMIN
ativo           BOOLEAN DEFAULT TRUE
criado_em       TIMESTAMP WITH TIME ZONE
atualizado_em   TIMESTAMP WITH TIME ZONE
```

---

### `tarefas`
Tarefas do utilizador com categorias, prioridades e estados.

```sql
id              BIGSERIAL PRIMARY KEY
uuid            UUID UNIQUE NOT NULL
utilizador_id   BIGINT → utilizadores(id)
titulo          VARCHAR(200) NOT NULL
descricao       TEXT
categoria       VARCHAR(50) DEFAULT 'GERAL'
prioridade      VARCHAR(20) DEFAULT 'MEDIA'   -- BAIXA | MEDIA | ALTA | URGENTE
estado          VARCHAR(30) DEFAULT 'PENDENTE' -- PENDENTE | EM_PROGRESSO | CONCLUIDA | CANCELADA
prazo           DATE
notas           TEXT
criado_em       TIMESTAMP WITH TIME ZONE
atualizado_em   TIMESTAMP WITH TIME ZONE
concluida_em    TIMESTAMP WITH TIME ZONE
```

---

### `regras_automacao`
Regras no formato SE (condição) → ENTÃO (ação).

```sql
id              BIGSERIAL PRIMARY KEY
uuid            UUID UNIQUE NOT NULL
utilizador_id   BIGINT → utilizadores(id)
nome            VARCHAR(150) NOT NULL
descricao       TEXT
condicao_tipo   VARCHAR(50) NOT NULL     -- TipoCondicao enum
condicao_valor  VARCHAR(500)             -- termos separados por vírgula
acao_tipo       VARCHAR(50) NOT NULL     -- TipoAcao enum
acao_config     JSONB                    -- configuração específica da ação
ativa           BOOLEAN DEFAULT TRUE
prioridade      INTEGER DEFAULT 0        -- maior = primeiro a ser avaliado
execucoes_total INTEGER DEFAULT 0
ultima_execucao TIMESTAMP WITH TIME ZONE
criado_em       TIMESTAMP WITH TIME ZONE
atualizado_em   TIMESTAMP WITH TIME ZONE
```

**Índice de performance (V8):**
```sql
idx_regras_utilizador_ativa_prioridade
    ON regras_automacao(utilizador_id, ativa, prioridade DESC)
    WHERE ativa = TRUE
```

---

### `eventos`
Eventos que despoletam as regras. Criados via web, API REST, ou webhooks externos.

```sql
id              BIGSERIAL PRIMARY KEY
uuid            UUID UNIQUE NOT NULL
utilizador_id   BIGINT → utilizadores(id)
tipo            VARCHAR(50) NOT NULL     -- TipoEvento enum (ex: EMAIL_RECEBIDO)
titulo          VARCHAR(200) NOT NULL
descricao       TEXT
fonte           VARCHAR(150)             -- origem do evento (Gmail, Zapier, etc.)
payload         JSONB                    -- dados estruturados do evento
processado      BOOLEAN DEFAULT FALSE
criado_em       TIMESTAMP WITH TIME ZONE
```

**Índice de performance (V8) — query mais frequente do motor:**
```sql
idx_eventos_utilizador_processado
    ON eventos(utilizador_id, processado, criado_em ASC)
    WHERE processado = FALSE
```

> ⚠️ **Nota:** Na v1.1 foi corrigido um bug onde eventos sem regra correspondente nunca eram marcados como `processado = true`, causando acumulação infinita na tabela.

---

### `execucoes_acao`
Histórico completo de todas as execuções de regras.

```sql
id              BIGSERIAL PRIMARY KEY
uuid            UUID UNIQUE NOT NULL
regra_id        BIGINT → regras_automacao(id)
evento_id       BIGINT → eventos(id)
utilizador_id   BIGINT → utilizadores(id)
estado          VARCHAR(30)   -- EXECUTANDO | SUCESSO | FALHA
resultado       TEXT          -- output da ação (resumo IA, mensagem, etc.)
erro            TEXT          -- mensagem de erro, se aplicável
duracao_ms      BIGINT        -- tempo de execução em milissegundos
metadata        JSONB         -- dados adicionais (regraId, eventoTipo, etc.)
criado_em       TIMESTAMP WITH TIME ZONE
atualizado_em   TIMESTAMP WITH TIME ZONE
```

**Índice de performance (V8):**
```sql
idx_execucoes_utilizador_estado
    ON execucoes_acao(utilizador_id, estado)
```

> 🔧 **v1.1:** O campo `metadata` foi migrado de `@Type(JsonType.class)` (vladmihalcea) para `@JdbcTypeCode(SqlTypes.JSON)` nativo do Hibernate 6. A dependência `vladmihalcea` foi removida do `pom.xml`.

---

### `notificacoes`
Notificações in-app por utilizador.

```sql
id              BIGSERIAL PRIMARY KEY
utilizador_id   BIGINT → utilizadores(id)
titulo          VARCHAR(200) NOT NULL
mensagem        TEXT
tipo            VARCHAR(30) DEFAULT 'INFO'  -- INFO | SUCESSO | AVISO | ERRO
lida            BOOLEAN DEFAULT FALSE
criado_em       TIMESTAMP WITH TIME ZONE
```

---

### `configuracoes_email`
Configuração IMAP por utilizador para leitura de emails.

```sql
id              BIGSERIAL PRIMARY KEY
utilizador_id   BIGINT UNIQUE → utilizadores(id)
imap_host       VARCHAR(200)
imap_port       INTEGER DEFAULT 993
imap_username   VARCHAR(200)
imap_password   VARCHAR(500)    -- armazenado em plaintext (melhorar em produção!)
usar_ssl        BOOLEAN DEFAULT TRUE
pasta           VARCHAR(100) DEFAULT 'INBOX'
ativo           BOOLEAN DEFAULT TRUE
criado_em       TIMESTAMP WITH TIME ZONE
atualizado_em   TIMESTAMP WITH TIME ZONE
```

---

### `resumos_ia`
Cache de respostas da IA para evitar chamadas redundantes à API OpenAI.

```sql
id              BIGSERIAL PRIMARY KEY
utilizador_id   BIGINT → utilizadores(id)
tipo            VARCHAR(50)     -- RESUMO | CHECKLIST | SUGESTAO
input_hash      VARCHAR(64)     -- hash do input para deduplicação
input           TEXT
output          TEXT
modelo          VARCHAR(50)
tokens_usados   INTEGER
criado_em       TIMESTAMP WITH TIME ZONE
```

---

### `persistent_logins`
Tabela padrão do Spring Security para Remember-Me persistente.

```sql
username        VARCHAR(64) NOT NULL
series          VARCHAR(64) PRIMARY KEY
token           VARCHAR(64) NOT NULL
last_used       TIMESTAMP NOT NULL
```

---

## 📊 View — `v_dashboard_utilizador`

View agregada usada pelo dashboard. Calcula métricas por utilizador em tempo real:

```sql
CREATE VIEW v_dashboard_utilizador AS
SELECT
    u.id                AS utilizador_id,
    COUNT(DISTINCT t.id) FILTER (WHERE t.estado != 'CONCLUIDA')  AS tarefas_pendentes,
    COUNT(DISTINCT t.id) FILTER (WHERE t.estado  = 'CONCLUIDA')  AS tarefas_concluidas,
    COUNT(DISTINCT r.id) FILTER (WHERE r.ativa = TRUE)           AS regras_ativas,
    COUNT(DISTINCT e.id) FILTER (WHERE e.processado = FALSE)     AS eventos_pendentes,
    COUNT(DISTINCT ea.id)                                         AS total_execucoes,
    COUNT(DISTINCT ea.id) FILTER (WHERE ea.estado = 'SUCESSO')   AS execucoes_sucesso,
    COUNT(DISTINCT ea.id) FILTER (WHERE ea.estado = 'FALHA')     AS execucoes_falha,
    COUNT(DISTINCT n.id) FILTER (WHERE n.lida = FALSE)           AS notificacoes_nao_lidas
FROM utilizadores u
LEFT JOIN tarefas t          ON t.utilizador_id = u.id
LEFT JOIN regras_automacao r ON r.utilizador_id = u.id
LEFT JOIN eventos e          ON e.utilizador_id = u.id
LEFT JOIN execucoes_acao ea  ON ea.utilizador_id = u.id
LEFT JOIN notificacoes n     ON n.utilizador_id = u.id
GROUP BY u.id;
```

---

## 凸(⊙▂⊙ ) Diagrama de Relações

```
utilizadores (1)
    ├── (N) tarefas
    ├── (N) regras_automacao
    │         └── (N) execucoes_acao
    ├── (N) eventos
    │         └── (N) execucoes_acao
    ├── (N) notificacoes
    ├── (1) configuracoes_email
    └── (N) resumos_ia
```

---

## ╮(﹀_﹀")╭ Dados Seed (utilizadores criados pelo Flyway)

| Email                | Senha           | Role   | Criado em |
|----------------------|-----------------|--------|-----------|
| `admin@tarefeiro.pt` | `admin123`      | ADMIN  | V2        |
| `joao@exemplo.pt`    | `user123`       | USER   | V3        |
| `insrsd@gmail.com`   | `tarefeiro2025` | ADMIN  | V7        |
