# 🔌 API REST — O Tarefeiro v1.1

Base URL: `http://localhost:8081/api/v1`

Todas as respostas seguem o envelope padrão:

```json
{
  "sucesso": true,
  "mensagem": "Operação bem-sucedida",
  "dados": { ... },
  "total": 42,
  "timestamp": "2025-05-26T12:00:00"
}
```

**Erros:**
```json
{
  "sucesso": false,
  "mensagem": "Credenciais inválidas.",
  "timestamp": "2025-05-26T12:00:00"
}
```

**Códigos HTTP:**

| Código  | Significado                               |
|---------|-------------------------------------------|
| 200     | OK                                        |
| 201     | Criado                                    |
| 400     | Validação falhou                          |
| 401     | Não autenticado (token em falta/inválido) |
| 403     | Sem permissão                             |
| 404     | Não encontrado                            |
| 500     | Erro interno                              |

---

## 🔑 Autenticação

### POST /auth/login
Obtém os tokens JWT (access + refresh).

**Body:**
```json
{ "email": "admin@tarefeiro.pt", "senha": "admin123" }
```

**Response:**
```json
{
  "sucesso": true,
  "mensagem": "Login efetuado com sucesso!",
  "dados": {
    "accessToken": "eyJhbGciOiJIUzI1NiJ9...",
    "refreshToken": "eyJhbGciOiJIUzI1NiJ9...",
    "tipo": "Bearer",
    "expiresIn": 86400,
    "email": "admin@tarefeiro.pt",
    "nome": "Administrador",
    "role": "ADMIN"
  }
}
```

```bash
curl -X POST http://localhost:8081/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"admin@tarefeiro.pt","senha":"admin123"}'
```

---

### POST /auth/refresh
Renova o access token sem fazer login novamente.

**Header:** `Authorization: Bearer <refresh_token>`

```bash
curl -X POST http://localhost:8081/api/v1/auth/refresh \
  -H "Authorization: Bearer $REFRESH_TOKEN"
```

---

### GET /auth/me
Dados do utilizador autenticado.

**Header:** `Authorization: Bearer <access_token>`

```bash
TOKEN="eyJhbGciOiJIUzI1NiJ9..."
curl -H "Authorization: Bearer $TOKEN" http://localhost:8081/api/v1/auth/me
```

---

## ⚡ Regras de Automação

Todos os endpoints requerem `Authorization: Bearer <token>`.

| Método | Endpoint              | Descrição                           |
|--------|-----------------------|-------------------------------------|
| GET    | /regras               | Lista todas as regras do utilizador |
| GET    | /regras/ativas        | Só regras com `ativa=true`          |
| GET    | /regras/{id}          | Detalhe de uma regra                |
| POST   | /regras               | Criar nova regra                    |
| PUT    | /regras/{id}          | Atualizar regra completa            |
| PATCH  | /regras/{id}/alternar | Ativar/desativar (toggle)           |
| DELETE | /regras/{id}          | Eliminar regra                      |

### Criar uma regra

```bash
curl -X POST http://localhost:8081/api/v1/regras \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "nome": "Arquivar newsletters",
    "condicaoTipo": "EMAIL_ASSUNTO_CONTEM",
    "condicaoValor": "newsletter,promoção,unsubscribe",
    "acaoTipo": "ARQUIVAR_EMAIL",
    "acaoConfig": "{\"pasta\":\"Newsletters\"}",
    "ativa": true,
    "prioridade": 10
  }'
```

### Toggle ativo/inativo

```bash
curl -X PATCH -H "Authorization: Bearer $TOKEN" \
  http://localhost:8081/api/v1/regras/1/alternar
```

### Eliminar

```bash
curl -X DELETE -H "Authorization: Bearer $TOKEN" \
  http://localhost:8081/api/v1/regras/1
```

---

## 📅 Eventos

| Método | Endpoint           | Descrição             |
|--------|--------------------|-----------------------|
| GET    | /eventos           | Lista paginada        |
| GET    | /eventos/pendentes | Eventos por processar |
| GET    | /eventos/{id}      | Detalhe               |
| POST   | /eventos           | Criar evento manual   |
| GET    | /eventos/stats     | Estatísticas          |

```bash
# Criar evento manual via API
curl -X POST http://localhost:8081/api/v1/eventos \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "tipo": "EMAIL_RECEBIDO",
    "titulo": "Newsletter Tech Weekly",
    "descricao": "Artigo sobre IA e automação",
    "fonte": "Gmail"
  }'
```

---

## 📊 Dashboard

| Método  | Endpoint                           | Descrição                      |
|---------|------------------------------------|--------------------------------|
| GET     | /dashboard                         | Stats completas do utilizador  |
| GET     | /dashboard/notificacoes            | Notificações não lidas         |
| PATCH   | /dashboard/notificacoes/ler-todas  | Marcar todas como lidas        |
| GET     | /dashboard/health                  | Health check público           |

```bash
# Stats
curl -H "Authorization: Bearer $TOKEN" http://localhost:8081/api/v1/dashboard

# Notificações
curl -H "Authorization: Bearer $TOKEN" http://localhost:8081/api/v1/dashboard/notificacoes

# Health (público, sem autenticação)
curl http://localhost:8080/api/v1/dashboard/health
```

---

## 🪝 Webhooks

O Tarefeiro suporta **4 modos** de receber eventos externos.

---

### Modo 1 — JWT (utilizador autenticado)
`POST /webhooks/evento`

```bash
curl -X POST http://localhost:8081/api/v1/webhooks/evento \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "tipo": "EMAIL_RECEBIDO",
    "titulo": "Newsletter Tech Weekly",
    "descricao": "As melhores notícias de tecnologia",
    "fonte": "Gmail"
  }'
```

---

### Modo 2 — Webhook Secret (sistemas externos)
`POST /webhooks/externo`

Headers obrigatórios:
- `X-Webhook-Secret: <secret>` — valor definido em `WEBHOOK_SECRET`
- `X-Webhook-User-Email: utilizador@exemplo.pt`
- `X-Webhook-Source: zapier` (opcional, para logging)

```bash
curl -X POST http://localhost:8081/api/v1/webhooks/externo \
  -H "X-Webhook-Secret: webhook-secret-alterar-em-producao" \
  -H "X-Webhook-User-Email: joao@exemplo.pt" \
  -H "X-Webhook-Source: Zapier" \
  -H "Content-Type: application/json" \
  -d '{
    "tipo": "LINK_PARTILHADO",
    "titulo": "Artigo: The Future of AI",
    "url": "https://medium.com/article-xyz"
  }'
```

---

### Modo 3 — Gmail especializado
`POST /webhooks/gmail`

Aceita o formato nativo dos emails Gmail (subject, from, snippet):

```bash
curl -X POST http://localhost:8081/api/v1/webhooks/gmail \
  -H "X-Webhook-Secret: webhook-secret-alterar-em-producao" \
  -H "X-Webhook-User-Email: joao@exemplo.pt" \
  -H "Content-Type: application/json" \
  -d '{
    "subject": "Flash Sale — 50% off",
    "from": "loja@exemplo.com",
    "snippet": "Aproveita já esta promoção incrível..."
  }'
```

---

### Modo 4 — Link (extensão de browser)
`POST /webhooks/link`

```bash
curl -X POST http://localhost:8081/api/v1/webhooks/link \
  -H "X-Webhook-Secret: webhook-secret-alterar-em-producao" \
  -H "X-Webhook-User-Email: joao@exemplo.pt" \
  -H "Content-Type: application/json" \
  -d '{
    "url": "https://news.ycombinator.com/item?id=12345",
    "titulo": "Show HN: My new project"
  }'
```

---

### Health público
`GET /webhooks/health` — sem autenticação

```bash
curl http://localhost:8081/api/v1/webhooks/health
```

---

## Fooooood…ԅ(¯﹃¯ԅ) Tipos de Condição e Ação

### Condições (SE):

| Valor                     | Descrição                                                                         |
|---------------------------|-----------------------------------------------------------------------------------|
| `EMAIL_ASSUNTO_CONTEM`    | Assunto do email contém o(s) termo(s) — separados por vírgula                     |
| `EMAIL_REMETENTE_CONTEM`  | Remetente (from/fonte) contém o termo                                             |
| `EMAIL_PRIORIDADE`        | Payload contém o nível de prioridade (ex: `"ALTA"`)                               |
| `LINK_DOMINIO_CONTEM`     | Domínio do URL contém o termo                                                     |
| `LINK_TITULO_CONTEM`      | Título do link contém o termo                                                     |
| `EVENTO_TIPO`             | Tipo exato do evento (ex: `REUNIAO_AGENDADA`)                                     |
| `SEMPRE`                  | Executa sempre, sem avaliar condição                                              |

> ⚠️ Os termos em `condicaoValor` são separados por vírgula e a comparação é **case-insensitive**.

### Ações (ENTÃO):

| Valor                | Descrição                           | Exemplo `acaoConfig`                         |
|----------------------|-------------------------------------|----------------------------------------------|
| `ARQUIVAR_EMAIL`     | Arquiva email em pasta simulada     | `{"pasta":"Newsletters"}`                    |
| `RESUMIR_LINK`       | Gera resumo via IA do link/conteúdo | `{}`                                         |
| `CRIAR_CHECKLIST`    | Gera checklist via IA               | `{}`                                         |
| `ENVIAR_NOTIFICACAO` | Cria notificação in-app             | `{"mensagem":"Feito!","titulo":"Automação"}` |
| `ENVIAR_EMAIL`       | Envia email via SMTP configurado    | `{"para":"eu@mail.pt","assunto":"Alerta"}`   |
| `CRIAR_TAREFA`       | Regista nova tarefa                 | `{"lista":"Inbox","titulo":"Ver isto"}`      |
| `WEBHOOK_EXTERNO`    | Chama URL externa                   | `{"url":"https://..."}`                      |
| `GUARDAR_FICHEIRO`   | Guarda ficheiro em pasta            | `{"pasta":"uploads","nome":"ficheiro.txt"}`  |

### Tipos de Evento:

| Valor                | Descrição                              |
|----------------------|----------------------------------------|
| `EMAIL_RECEBIDO`     | Novo email recebido                    |
| `LINK_PARTILHADO`    | Link partilhado (ex: extensão browser) |
| `REUNIAO_AGENDADA`   | Evento de calendário agendado          |
| `TAREFA_CRIADA`      | Nova tarefa criada                     |
| `FICHEIRO_CARREGADO` | Novo ficheiro recebido                 |
| `MENSAGEM_RECEBIDA`  | Mensagem recebida (chat, etc.)         |
| `WEBHOOK`            | Evento genérico via webhook            |
| `MANUAL`             | Criado manualmente pelo utilizador     |
