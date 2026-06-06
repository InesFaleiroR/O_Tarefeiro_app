# 🌐 Endpoints — O Tarefeiro v1.1

Todos os endpoints web requerem sessão autenticada (excepto `/login` e `/utilizadores/registo`).
Todos os endpoints `/api/**` requerem `Authorization: Bearer <token>` (excepto `/api/v1/webhooks/health` e `/api/v1/dashboard/health`).

---

## 🔐 Autenticação Web

| Método  | Endpoint                | Descrição              |
|---------|-------------------------|------------------------|
| GET     | `/login`                | Página de login        |
| POST    | `/login`                | Processar login (form) |
| GET     | `/logout`               | Terminar sessão        |
| GET     | `/utilizadores/registo` | Página de registo      |
| POST    | `/utilizadores/registo` | Criar nova conta       |
| GET     | `/utilizadores/perfil`  | Ver/editar perfil      |

---

## 📊 Dashboard Web

| Método  | Endpoint     | Descrição                            |
|---------|--------------|--------------------------------------|
| GET     | `/dashboard` | Dashboard principal com estatísticas |

---

## 🗒️ Tarefas

| Método  | Endpoint                 | Descrição                              |
|---------|--------------------------|----------------------------------------|
| GET     | `/tarefas`               | Listar tarefas (paginada, com filtros) |
| GET     | `/tarefas/nova`          | Formulário nova tarefa                 |
| POST    | `/tarefas/nova`          | Criar tarefa                           |
| GET     | `/tarefas/{id}/editar`   | Formulário editar tarefa               |
| POST    | `/tarefas/{id}/editar`   | Atualizar tarefa                       |
| POST    | `/tarefas/{id}/concluir` | Marcar como concluída                  |
| POST    | `/tarefas/{id}/excluir`  | Eliminar tarefa                        |

---

## ⚡ Regras de Automação

| Método  | Endpoint                | Descrição                              |
|---------|-------------------------|----------------------------------------|
| GET     | `/regras`               | Listar todas as regras                 |
| GET     | `/regras/nova`          | Formulário nova regra                  |
| POST    | `/regras/nova`          | Criar regra                            |
| GET     | `/regras/{id}`          | Detalhe da regra + histórico execuções |
| GET     | `/regras/{id}/editar`   | Formulário editar regra                |
| POST    | `/regras/{id}/editar`   | Atualizar regra                        |
| POST    | `/regras/{id}/alternar` | Ativar/desativar regra                 |
| POST    | `/regras/{id}/excluir`  | Eliminar regra                         |

---

## 📅 Eventos

| Método  | Endpoint                | Descrição                                |
|---------|-------------------------|------------------------------------------|
| GET     | `/eventos`              | Listar eventos (paginada, 15 por página) |
| GET     | `/eventos/novo`         | Formulário novo evento                   |
| POST    | `/eventos/novo`         | Criar evento manual                      |
| GET     | `/eventos/{id}`         | Detalhe do evento                        |
| POST    | `/eventos/{id}/excluir` | Eliminar evento *(adicionado na v1.1)*   |

> ✅ **v1.1:** Corrigido erro 500 na listagem (campo `evento.fonte` estava referenciado como `evento.origem` no template). Adicionado endpoint de eliminação que estava em falta.

---

## 🔄 Execuções

| Método  | Endpoint          | Descrição                         |
|---------|-------------------|-----------------------------------|
| GET     | `/execucoes`      | Histórico de execuções (paginada) |
| GET     | `/execucoes/{id}` | Detalhe de uma execução           |

---

## 🤖 IA Assistant

| Método  | Endpoint        | Descrição                                            |
|---------|-----------------|------------------------------------------------------|
| GET     | `/ia`           | Página do assistente IA                              |
| POST    | `/ia/processar` | Processar pedido de IA (resumo, checklist, sugestão) |

---

## 📧 Email IMAP

| Método  | Endpoint            | Descrição                   |
|---------|---------------------|-----------------------------|
| GET     | `/email/configurar` | Página de configuração IMAP |
| POST    | `/email/configurar` | Guardar configuração IMAP   |
| POST    | `/email/testar`     | Testar ligação IMAP         |

---

## 🔔 Notificações

| Método  | Endpoint                  | Descrição                    |
|---------|---------------------------|------------------------------|
| POST    | `/notificacoes/{id}/ler`  | Marcar notificação como lida |
| POST    | `/notificacoes/ler-todas` | Marcar todas como lidas      |

---

## 🛡️ Administração (só ADMIN)

| Método  | Endpoint                             | Descrição               |
|---------|--------------------------------------|-------------------------|
| GET     | `/admin`                             | Painel de administração |
| GET     | `/admin/utilizadores`                | Gestão de utilizadores  |
| POST    | `/admin/utilizadores/{id}/desativar` | Desativar utilizador    |
| POST    | `/admin/utilizadores/{id}/ativar`    | Ativar utilizador       |

---

## 🔌 API REST — /api/v1

### Autenticação

| Método  | Endpoint               | Auth                   | Descrição                 |
|---------|------------------------|------------------------|---------------------------|
| POST    | `/api/v1/auth/login`   | Nenhuma                | Obter tokens JWT          |
| POST    | `/api/v1/auth/refresh` | Bearer (refresh token) | Renovar access token      |
| GET     | `/api/v1/auth/me`      | Bearer                 | Dados do utilizador atual |

### Regras

| Método  | Endpoint                       | Auth   | Descrição            |
|---------|--------------------------------|--------|----------------------|
| GET     | `/api/v1/regras`               | Bearer | Listar regras        |
| GET     | `/api/v1/regras/ativas`        | Bearer | Só regras ativas     |
| GET     | `/api/v1/regras/{id}`          | Bearer | Detalhe              |
| POST    | `/api/v1/regras`               | Bearer | Criar                |
| PUT     | `/api/v1/regras/{id}`          | Bearer | Atualizar            |
| PATCH   | `/api/v1/regras/{id}/alternar` | Bearer | Toggle ativo/inativo |
| DELETE  | `/api/v1/regras/{id}`          | Bearer | Eliminar             |

### Eventos

| Método  | Endpoint                    | Auth   | Descrição             |
|---------|-----------------------------|--------|-----------------------|
| GET     | `/api/v1/eventos`           | Bearer | Listar (paginada)     |
| GET     | `/api/v1/eventos/pendentes` | Bearer | Eventos por processar |
| GET     | `/api/v1/eventos/{id}`      | Bearer | Detalhe               |
| POST    | `/api/v1/eventos`           | Bearer | Criar evento manual   |
| GET     | `/api/v1/eventos/stats`     | Bearer | Estatísticas          |

### Dashboard

| Método  | Endpoint                                   | Auth    | Descrição               |
|---------|--------------------------------------------|---------|-------------------------|
| GET     | `/api/v1/dashboard`                        | Bearer  | Stats completas         |
| GET     | `/api/v1/dashboard/notificacoes`           | Bearer  | Notificações não lidas  |
| PATCH   | `/api/v1/dashboard/notificacoes/ler-todas` | Bearer  | Marcar todas como lidas |
| GET     | `/api/v1/dashboard/health`                 | Nenhuma | Health check público    |

### Webhooks

| Método  | Endpoint                   | Auth             | Descrição                               |
|---------|----------------------------|------------------|-----------------------------------------|
| POST    | `/api/v1/webhooks/evento`  | Bearer           | Receber evento (utilizador autenticado) |
| POST    | `/api/v1/webhooks/externo` | X-Webhook-Secret | Sistemas externos (Zapier, IFTTT)       |
| POST    | `/api/v1/webhooks/gmail`   | X-Webhook-Secret | Integração Gmail especializada          |
| POST    | `/api/v1/webhooks/link`    | X-Webhook-Secret | Partilha de links (extensão browser)    |
| GET     | `/api/v1/webhooks/health`  | Nenhuma          | Health check público                    |
