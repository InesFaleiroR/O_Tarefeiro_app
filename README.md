<div align="center">

# ⚡ O Tarefeiro

### Assistente inteligente de automação com API REST + Webhooks + IA

*"SE isto acontecer → ENTÃO faz aquilo"*

[![Java](https://img.shields.io/badge/Java-21-orange)](https://adoptium.net)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.5-brightgreen)](https://spring.io/projects/spring-boot)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-15+-blue)](https://www.postgresql.org)
[![JWT](https://img.shields.io/badge/JWT-0.12.5-purple)](https://github.com/jwtk/jjwt)
[![OpenAI](https://img.shields.io/badge/OpenAI-GPT--4o--mini-black)](https://platform.openai.com)

</div>

---

## ≽^•⩊•^≼ O que é o Tarefeiro?

O **Tarefeiro** é uma webapp de automação inteligente que combina:
- 🌐 **Interface Web** — Thymeleaf dark-theme completo
- 🔌 **API REST** — autenticada com JWT para integrações programáticas
- 🪝 **Webhooks** — recebe eventos de qualquer sistema externo (Gmail, Zapier, IFTTT…)
- 🤖 **IA integrada** — resumos, checklists e sugestões com OpenAI (GPT-4o-mini)

> ◕⩊◕ *O teu assistente silencioso que trabalha enquanto dormes.*

---

## （＾ω＾） Funcionalidades Completas

| Funcionalidade                           | Web  | API REST        |
|------------------------------------------|------|-----------------|
| ⚡ Motor de Automação SE → ENTÃO          | ✅    | ✅ via webhook   |
| 🤖 Assistente IA (resumos, checklists)   | ✅    | —               |
| 🔑 Autenticação JWT                      | —    | ✅               |
| 🪝 Receber webhooks externos             | —    | ✅               |
| 📊 Dashboard de estatísticas             | ✅    | ✅               |
| 🔔 Notificações in-app                   | ✅    | ✅               |
| 🗒️ Gestão de Tarefas                    | ✅    | —               |
| 📧 Configuração IMAP                     | ✅    | —               |
| 🔒 Remember-Me persistente               | ✅    | —               |
| 🌐 CORS configurado                      | —    | ✅               |
| 🛡️ Painel de administração              | ✅    | —               |

---

## ┐('～` )┌ Stack Tecnológico

```
Backend:       Java 21 + Spring Boot 3.2.5
Frontend:      Thymeleaf + CSS Dark Theme custom + Bootstrap Icons
Base de Dados: PostgreSQL 15+ com Flyway (migrações automáticas, V1→V8)
Segurança:     Spring Security (dual-chain: Web + API) + BCrypt(12) + JWT
JWT:           JJWT 0.12.5 (io.jsonwebtoken) — HS256
ORM:           Spring Data JPA + Hibernate 6 (nativo, sem vladmihalcea)
HTTP Client:   OkHttp 4.12.0 (chamadas à API OpenAI)
Build:         Maven 3.9+ (com Maven Wrapper mvnw)
IA:            OpenAI API (GPT-4o-mini) com fallback simulado quando sem chave
Scheduler:     Spring @Scheduled com thread pool dedicado (tarefeiro-scheduler-)
```

---

## ╰(◣﹏◢)╯ Pré-requisitos

- ☕ **Java 21 JDK** → [adoptium.net](https://adoptium.net)
- 🐘 **PostgreSQL 15+** → [postgresql.org](https://www.postgresql.org/download/)
- 🔧 **Maven 3.9+** → [maven.apache.org](https://maven.apache.org) *(ou usa o `mvnw` incluído)*
- 💻 **IntelliJ IDEA** (recomendado) ou VS Code + Extension Pack for Java
- 🗄️ **pgAdmin 4** (opcional, para ver a BD visualmente)

---

## (˶˃⤙˂˶) Instalação Passo a Passo

### 1️⃣ Preparar a Base de Dados PostgreSQL

Abre o **pgAdmin** ou o terminal `psql` e executa:

```sql
-- Criar utilizador (opcional — podes usar o postgres diretamente)
CREATE USER tarefeiro_user WITH PASSWORD 'tarefeiro_pass';

-- Criar a base de dados
CREATE DATABASE tarefeiro_db OWNER tarefeiro_user;

-- Dar todas as permissões
GRANT ALL PRIVILEGES ON DATABASE tarefeiro_db TO tarefeiro_user;
```

> ⸜( ˙˘˙)⸝ **O Flyway cria automaticamente TODAS as tabelas** (V1 a V8) na primeira execução. Não precisas de correr nenhum SQL manualmente!

---

### 2️⃣ Configurar Variáveis de Ambiente

**Método A — Editar `application.yaml` diretamente** (mais simples para dev local):
```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/tarefeiro_db
    username: tarefeiro_user
    password: tarefeiro_pass
```

**Método B — Variáveis de ambiente** (recomendado para produção):
```bash
# Base de dados
export PGHOST=localhost
export PGPORT=5432
export PGDATABASE=tarefeiro_db
export PGUSER=tarefeiro_user
export PGPASSWORD=tarefeiro_pass

# Segurança (OBRIGATÓRIO alterar em produção!)
export JWT_SECRET=$(openssl rand -base64 64)
export WEBHOOK_SECRET=meu-secret-seguro-aqui

# OpenAI (opcional — o app funciona sem ela com respostas simuladas)
export OPENAI_API_KEY=sk-...

# Email SMTP (opcional)
export MAIL_HOST=smtp.gmail.com
export MAIL_USER=o-teu@gmail.com
export MAIL_PASSWORD=app-password-aqui

# No Windows (PowerShell)
$env:PGPASSWORD = "tarefeiro_pass"
$env:JWT_SECRET = "..."
```

---

### 3️⃣ Correr a Aplicação

```bash
# Navega para a pasta do projeto
cd tarefeiro-app

# Compilar (primeira vez demora enquanto descarrega as dependências Maven)
./mvnw clean install -DskipTests

# Executar
./mvnw spring-boot:run

# No Windows
mvnw.cmd spring-boot:run
```

**No IntelliJ IDEA:**
1. `File → Open` → seleciona a pasta `tarefeiro-app`
2. Aguarda o Maven importar as dependências (barra de progresso em baixo)
3. Clica em ▶️ `Run TarefeiroApplication`
4. Quando vires `Started TarefeiroApplication in X.XXX seconds` → está pronto!

---

### 4️⃣ Aceder à Aplicação

```
🌐 Interface Web  → http://localhost:8080
🔌 API REST       → http://localhost:8080/api/v1
🪝 Webhooks       → http://localhost:8080/api/v1/webhooks
💓 Health Check   → http://localhost:8080/api/v1/dashboard/health
```

#### Credenciais de Teste (criadas pelo Flyway automaticamente)

| Utilizador    | Email                  | Senha        | Role  |
|---------------|------------------------|--------------|-------|
| Administrador | `admin@tarefeiro.pt`   | `admin123`   | ADMIN |
| João Silva    | `joao@exemplo.pt`      | `user123`    | USER  |
| Inês          | `insrsd@gmail.com`     | `User123`    | USER  |

---

## ≖‿≖ Estrutura do Projeto

```
tarefeiro-app/
├── pom.xml                                   ← Dependências Maven
├── mvnw / mvnw.cmd                           ← Maven Wrapper
├── README.md                                 ← Este ficheiro
├── docs/
│   ├── api-rest.md                           ← Documentação completa da API REST
│   ├── automacao.md                          ← Como funciona o motor de automação
│   ├── base-dados.md                         ← Schema da base de dados
│   └── endpoints.md                          ← Todos os endpoints Web + API
│
└── src/main/java/com/tarefeiro/
    ├── TarefeiroApplication.java             ← Entrada + @EnableScheduling
    │
    ├── config/
    │   └── SecurityConfig.java               ← Dual-chain: Web (sessão) + API (JWT)
    │
    ├── security/
    │   ├── JwtUtil.java                      ← Gerar/validar/refresh tokens JWT
    │   └── JwtAuthFilter.java                ← Filtro que intercepta /api/**
    │
    ├── api/                                  ← API REST completa
    │   ├── controller/
    │   │   ├── AuthApiController.java        ← POST /api/v1/auth/{login,refresh,me}
    │   │   ├── RegraApiController.java       ← CRUD /api/v1/regras
    │   │   ├── EventoApiController.java      ← /api/v1/eventos
    │   │   └── DashboardApiController.java   ← /api/v1/dashboard
    │   ├── webhook/
    │   │   └── WebhookController.java        ← 4 modos: JWT, Secret, Gmail, Link
    │   └── dto/
    │       ├── ApiResponse.java              ← Envelope padrão JSON
    │       ├── AuthRequest/Response.java
    │       ├── WebhookPayload.java
    │       ├── RegraApiDTO.java
    │       └── EventoApiDTO.java
    │
    ├── controller/                           ← Controladores Web (Thymeleaf)
    │   ├── DashboardController.java
    │   ├── EventoController.java             ← inclui POST /{id}/excluir (corrigido)
    │   ├── RegraAutomacaoController.java
    │   ├── TarefaController.java
    │   ├── ExecucaoController.java
    │   ├── IAController.java
    │   ├── ConfiguracaoEmailController.java
    │   ├── NotificacaoController.java
    │   ├── UtilizadorController.java
    │   ├── AdminController.java
    │   └── HomeController.java
    │
    ├── model/                                ← Entidades JPA
    │   ├── Utilizador.java
    │   ├── Tarefa.java
    │   ├── Evento.java                       ← payload: Map<String,Object> JSONB
    │   ├── RegraAutomacao.java               ← acaoConfig: String JSONB
    │   ├── ExecucaoAcao.java                 ← metadata: Map JSONB (Hibernate 6 nativo)
    │   ├── Notificacao.java
    │   └── ConfiguracaoEmail.java
    │
    ├── repository/                           ← Spring Data JPA Repositories
    ├── service/                              ← Interfaces + implementações
    │
    ├── automation/                           ← ★ Motor de automação
    │   ├── MotorAutomacao.java               ← @Scheduled — verificação a cada 60s
    │   ├── EventoProcessadorService.java     ← @Transactional por utilizador (isolado)
    │   └── RegraExecutor.java                ← Executa ações, usa ObjectMapper p/ JSON
    │
    ├── ai/
    │   └── InterpretadorIAService.java       ← Chamadas OpenAI com OkHttp + fallback
    │
    ├── dto/                                  ← DTOs web (formulários Thymeleaf)
    ├── enums/
    │   ├── TipoEvento.java                   ← 8 tipos de evento
    │   ├── TipoAcao.java                     ← 8 tipos de ação
    │   ├── TipoCondicao.java                 ← 7 tipos de condição
    │   └── EstadoExecucao.java
    └── exception/
        └── GlobalExceptionHandler.java       ← Handlers Web + API (sem stack traces)
```

---

## 🔌 API REST — Referência Rápida

### Autenticação

```bash
# Login
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"admin@tarefeiro.pt","senha":"admin123"}'

# Guardar o token
TOKEN="eyJhbGciOiJIUzI1NiJ9..."

# Usar em qualquer pedido
curl -H "Authorization: Bearer $TOKEN" http://localhost:8080/api/v1/regras
```

> 📖 Documentação completa em `docs/api-rest.md`

---

## ⚡ Motor de Automação

O motor verifica eventos pendentes a **cada 60 segundos** (configurável) e executa as regras por ordem de prioridade.

**Arquitetura corrigida (v1.1):**
```
@Scheduled (MotorAutomacao)
    └─ para cada utilizador ativo:
           └─ EventoProcessadorService.processarPorUtilizador()
                  └─ @Transactional isolado por utilizador
                         └─ RegraExecutor.executar(regra, evento)
```

> 📖 Detalhes completos em `docs/automacao.md`

---

## 🗄️ Base de Dados

8 migrações Flyway (V1→V8), aplicadas automaticamente:

| Versão   | Descrição                                                                  |
|----------|----------------------------------------------------------------------------|
| V1       | Schema inicial (todas as tabelas + índices base)                           |
| V2       | Dados seed (utilizadores, regras, eventos de teste)                        |
| V3       | Persistent logins (Remember-Me)                                            |
| V4       | Suporte email/tarefas                                                      |
| V5       | Fix utilizadores seed                                                      |
| V6       | Fix geral de schema                                                        |
| V7       | Utilizador insrsd + config IMAP                                            |
| V8       | Fix condição REUNIAO→REUNIAO_AGENDADA + 3 índices compostos de performance |

> 📖 Schema detalhado em `docs/base-dados.md`

---

## ╮(﹀_﹀")╭ Variáveis de Ambiente

| Variável            | Padrão                      | Descrição                      |
|---------------------|-----------------------------|--------------------------------|
| `PGHOST`            | `localhost`                 | Host PostgreSQL                |
| `PGPORT`            | `5432`                      | Porta PostgreSQL               |
| `PGDATABASE`        | `Tarefeiro`                 | Nome da BD                     |
| `PGUSER`            | `postgres`                  | Utilizador BD                  |
| `PGPASSWORD`        | `12345`                     | Senha BD                       |
| `OPENAI_API_KEY`    | `""`                        | Chave OpenAI (opcional)        |
| `OPENAI_MODEL`      | `gpt-4o-mini`               | Modelo a usar                  |
| `OPENAI_BASE_URL`   | `https://api.openai.com/v1` | URL base da API OpenAI         |
| `JWT_SECRET`        | *(base64 padrão)*           | **ALTERAR EM PRODUÇÃO!**       |
| `JWT_EXPIRATION_MS` | `86400000`                  | Validade do access token (24h) |
| `JWT_REFRESH_MS`    | `604800000`                 | Validade do refresh token (7d) |
| `WEBHOOK_SECRET`    | *(valor padrão)*            | **ALTERAR EM PRODUÇÃO!**       |
| `MAIL_HOST`         | `smtp.gmail.com`            | Servidor SMTP                  |
| `MAIL_USER`         | `""`                        | Email para envio               |
| `MAIL_PASSWORD`     | `""`                        | Senha/App Password do email    |

---

## p(╬ Ò ‸ Ó)q Troubleshooting

**❌ `Connection refused` na base de dados**
```bash
# Verifica se o PostgreSQL está ativo
sudo systemctl status postgresql          # Linux
brew services list | grep postgresql      # macOS
# Windows: Serviços → PostgreSQL → Iniciar
```

**❌ `FlywayException: validate failed`**
```sql
-- Apaga o schema e recomeça (CUIDADO: perde todos os dados!)
DROP SCHEMA public CASCADE;
CREATE SCHEMA public;
-- Reinicia a app — o Flyway recria tudo automaticamente
```

**❌ Erro 500 na página de Eventos**
> Corrigido na v1.1: campo `evento.origem` renomeado para `evento.fonte` no template.
> Garante que estás a usar a versão mais recente dos ficheiros.

**❌ Botão "Eliminar" evento não funciona**
> Corrigido na v1.1: endpoint `POST /eventos/{id}/excluir` adicionado ao controller.

**❌ `401 Unauthorized` na API**
```bash
# Certifica que envias o token corretamente (com espaço após "Bearer")
curl -H "Authorization: Bearer eyJ..."
```

**❌ `401` no webhook externo**
```bash
# O secret padrão é:
curl -H "X-Webhook-Secret: webhook-secret-alterar-em-producao" ...
```

**❌ A IA retorna respostas simuladas**
```
Define OPENAI_API_KEY para obter respostas reais.
O app funciona normalmente com o fallback simulado.
```

**❌ `Port 8080 already in use`**
```bash
lsof -i :8080 | awk 'NR>1{print $2}' | xargs kill -9  # macOS/Linux
# Ou muda a porta em application.yaml: server.port=8090
```

---

## ┌∩┐(◣_◢)┌∩┐ Segurança

### Arquitetura Dual-Chain
```
Pedido HTTP
    │
    ├─ /api/** ──→ [JwtAuthFilter] ──→ Stateless (sem sessão, sem CSRF)
    │                                   ↑ JWT obrigatório em Authorization: Bearer
    │
    └─ /** ─────→ [Session + CSRF] ──→ Formulário login + Remember-Me
                                        ↑ Cookie de sessão HttpOnly
```

### Boas Práticas Implementadas
- 🔒 **BCrypt** strength 12 para senhas
- 🛡️ **CSRF** em todos os formulários web
- 🔑 **JWT HS256** com access token (24h) + refresh token (7d)
- 🕒 **Remember-Me** com tokens persistidos na BD (não cookie simples)
- ✅ **Validação** Bean Validation em todos os inputs
- 🚫 **Error handling** global que não vaza stack traces
- 🌐 **CORS** configurado para a API REST

> (_　_|||) *Em produção: usa HTTPS, muda JWT_SECRET e WEBHOOK_SECRET!*

---

## 凸(⊙▂⊙ ) Integração com Sistemas Externos

### Zapier
1. Trigger: qualquer app (Gmail, RSS, etc.)
2. Ação: **Webhook by Zapier → POST**
3. URL: `https://teu-dominio.com/api/v1/webhooks/externo`
4. Headers: `X-Webhook-Secret` + `X-Webhook-User-Email`
5. Body: `{"tipo":"EMAIL_RECEBIDO","titulo":"{{subject}}"}`

### IFTTT
1. Trigger: Gmail / RSS / etc.
2. Ação: **Webhooks → Make a web request → POST → application/json**
3. URL + Headers igual ao Zapier acima

### Extensão Browser
```javascript
fetch('https://teu-dominio.com/api/v1/webhooks/link', {
  method: 'POST',
  headers: {
    'Content-Type': 'application/json',
    'X-Webhook-Secret': 'o-teu-secret',
    'X-Webhook-User-Email': 'o-teu@email.pt'
  },
  body: JSON.stringify({ url: window.location.href, titulo: document.title })
});
```

---

## (╥﹏╥) Comandos Maven Úteis

```bash
./mvnw clean install -DskipTests    # Compilar (sem testes)
./mvnw spring-boot:run              # Executar em modo dev
./mvnw test                         # Correr testes
./mvnw clean package -DskipTests    # Criar JAR para produção
java -jar target/tarefeiro-*.jar    # Executar o JAR final

./mvnw dependency:tree              # Ver árvore de dependências
./mvnw spring-boot:run -Dspring-boot.run.profiles=prod  # Perfil produção
```

---

## (╥﹏╥) Funcionalidades Futuras

- [ ] 🌐 Integração nativa Gmail API (OAuth2)
- [ ] 📱 App móvel (Flutter / React Native)
- [ ] 📊 Gráficos de analytics com Chart.js
- [ ] ⏰ Regras agendadas (cron expressions)
- [ ] 🤝 Integração Slack / Discord / Teams
- [ ] 🔄 Importar/exportar regras (JSON)
- [ ] 🌍 Multi-idioma (i18n)
- [ ] 📤 SDK cliente (Python, Node.js)
- [ ] 🐳 Docker + docker-compose

---

## 📋 Changelog

### v1.1 (correções críticas)
- ✅ Fix `MotorAutomacao`: `@Transactional` isolado por utilizador via `EventoProcessadorService`
- ✅ Fix eventos sem regra correspondente: deixavam de ficar presos na fila para sempre
- ✅ Fix condição seed `REUNIAO` → `REUNIAO_AGENDADA` (migração V8)
- ✅ Fix `openai.base-url`: corrigido de `https://openai.com` para `https://api.openai.com/v1`
- ✅ Fix `spring.mail.host`: corrigido de `://gmail.com` para `smtp.gmail.com`
- ✅ Fix `listaeventos.html`: campo `evento.origem` → `evento.fonte`
- ✅ Fix botão eliminar evento: endpoint `POST /eventos/{id}/excluir` adicionado
- ✅ Fix `RegraExecutor`: parser JSON manual substituído por `ObjectMapper`
- ✅ Fix `ExecucaoAcao`: migrado de `vladmihalcea` para `@JdbcTypeCode` nativo Hibernate 6
- ✅ 3 índices compostos adicionados (V8) para performance do motor
- ✅ Thread pool dedicado para o scheduler Spring

---

##   /) /) ~ ┏━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━┓
## ( •-• ) ~  Por que é que ainda fazes tarefas
## /づ づ ~    manualmente?! O Tarefeiro faz isso!
##           ┗━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━┛

---

## ＼(o￣∇￣o)/ Licença

MIT License — usa, modifica e distribui!

---

<div align="center">

Feito com ⚡ e ☕

*O Tarefeiro — porque o teu tempo vale mais que tarefas repetitivas.*

> (ദ്ദി˙ᗜ˙) *Boa sorte e boas automações!*

> ≽^•⩊•^≼ *Encontraste um bug? Abre uma issue. Tens uma ideia? Abre um PR.*
≽^•⩊•^≼    ≽^•⩊•^≼    ≽^•⩊•^≼    ≽^•⩊•^≼
</div>
