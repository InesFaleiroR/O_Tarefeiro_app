# ⚡ Motor de Automação — O Tarefeiro v1.1

## ≽^•⩊•^≼ O que é o Motor?

O Motor de Automação é o coração do Tarefeiro. É ele que avalia os eventos pendentes e decide quais regras devem ser executadas — sem intervenção humana.

Funciona como um agente silencioso em background: **verifica eventos a cada 60 segundos** (configurável) e executa as ações correspondentes automaticamente.

---

## （＾ω＾） Arquitetura (v1.1 — corrigida)

A versão anterior tinha um problema crítico de Spring AOP: o `@Transactional` numa chamada interna ao mesmo bean era silenciosamente ignorado. Na v1.1, o processamento foi separado em dois componentes:

```
@Scheduled (MotorAutomacao — a cada 60s)
    │
    ├─ Busca todos os utilizadores ativos
    │
    └─ Para cada utilizador:
           └─ EventoProcessadorService.processarPorUtilizador(utilizador)
                  │
                  ├─ @Transactional REAL (Spring AOP funciona corretamente)
                  ├─ Isolado por utilizador (falha de 1 não afeta os restantes)
                  │
                  ├─ Lista eventos pendentes do utilizador
                  ├─ Lista regras ativas por prioridade (DESC)
                  │
                  └─ Para cada evento:
                         ├─ Verifica condição de cada regra (por ordem de prioridade)
                         ├─ Se encontrar correspondência → RegraExecutor.executar()
                         └─ Marca evento como processado (com ou sem regra encontrada)
```

> ◕⩊◕ *Eventos que não correspondem a nenhuma regra são também marcados como processados — evitando acumulação infinita na fila.*

---

## ┐('～` )┌ Fluxo de Execução Detalhado

### Passo 1 — Verificação periódica
`MotorAutomacao` é um `@Component` com `@Scheduled(fixedDelay=60000ms)`.
Corre numa thread do pool dedicado `tarefeiro-scheduler-*`.

### Passo 2 — Busca de eventos pendentes
```sql
SELECT * FROM eventos
WHERE utilizador_id = ? AND processado = FALSE
ORDER BY criado_em ASC
```
*(índice composto `idx_eventos_utilizador_processado` garante performance)*

### Passo 3 — Avaliação de condições
Para cada evento, percorre as regras ativas por prioridade decrescente:
```java
switch (regra.getCondicaoTipo()) {
    case "EMAIL_ASSUNTO_CONTEM" → verifica titulo + payload
    case "EMAIL_REMETENTE_CONTEM" → verifica fonte + payload
    case "EMAIL_PRIORIDADE" → verifica payload
    case "LINK_DOMINIO_CONTEM" → verifica fonte + payload
    case "LINK_TITULO_CONTEM" → verifica titulo + payload
    case "EVENTO_TIPO" → compara tipo exato (case-insensitive)
    case "SEMPRE" → sempre verdadeiro
}
```
> Todas as comparações são **case-insensitive**. Múltiplos termos separados por vírgula — basta **um** corresponder.

### Passo 4 — Execução da ação
`RegraExecutor` executa a ação configurada na regra:
1. Cria registo `ExecucaoAcao` com estado `EXECUTANDO`
2. Executa a ação (pode chamar IA, criar tarefa, etc.)
3. Atualiza o registo para `SUCESSO` ou `FALHA`
4. Em caso de falha: cria notificação in-app para o utilizador

### Passo 5 — Marcação do evento
Independentemente de haver ou não regra correspondente, o evento é marcado como `processado = true`.

---

## 凸(⊙▂⊙ ) Tipos de Condição

| Tipo                     | Como funciona                                               | Exemplo de valor        |
|--------------------------|-------------------------------------------------------------|-------------------------|
| `EMAIL_ASSUNTO_CONTEM`   | Verifica se titulo ou payload contém algum dos termos       | `newsletter,promoção`   |
| `EMAIL_REMETENTE_CONTEM` | Verifica se fonte, payload ou texto completo contém o termo | `loja@exemplo.com`      |
| `EMAIL_PRIORIDADE`       | Verifica se payload contém o nível de prioridade            | `ALTA`                  |
| `LINK_DOMINIO_CONTEM`    | Verifica se fonte ou payload contém o domínio               | `medium.com,github.com` |
| `LINK_TITULO_CONTEM`     | Verifica se titulo ou payload contém o termo                | `tutorial,how to`       |
| `EVENTO_TIPO`            | Compara o tipo exato do evento                              | `REUNIAO_AGENDADA`      |
| `SEMPRE`                 | Sempre verdadeiro — executa para qualquer evento            | *(vazio)*               |

---

## Fooooood…ԅ(¯﹃¯ԅ) Tipos de Ação

| Tipo                 | O que faz                                   | `acaoConfig` exemplo                       |
|----------------------|---------------------------------------------|--------------------------------------------|
| `ARQUIVAR_EMAIL`     | Regista arquivamento numa pasta (simulado)  | `{"pasta":"Newsletters"}`                  |
| `RESUMIR_LINK`       | Chama a IA para gerar um resumo do conteúdo | `{}`                                       |
| `CRIAR_CHECKLIST`    | Chama a IA para gerar uma checklist         | `{}`                                       |
| `ENVIAR_NOTIFICACAO` | Cria notificação in-app                     | `{"mensagem":"Feito!","titulo":"Alerta"}`  |
| `ENVIAR_EMAIL`       | Envia email via SMTP configurado            | `{"para":"eu@mail.pt","assunto":"Alerta"}` |
| `CRIAR_TAREFA`       | Regista uma nova tarefa                     | `{"lista":"Inbox"}`                        |
| `WEBHOOK_EXTERNO`    | Faz POST para URL externa                   | `{"url":"https://..."}`                    |
| `GUARDAR_FICHEIRO`   | Guarda ficheiro em pasta                    | `{"pasta":"uploads"}`                      |

> ⚠️ O `acaoConfig` é um **JSON em formato string** — usa aspas escapadas em curl: `"{\"pasta\":\"Inbox\"}"`

---

## ≖‿≖ Configuração

No `application.yaml`:

```yaml
tarefeiro:
  automacao:
    intervalo-verificacao-ms: 60000   # Padrão: 60 segundos

spring:
  task:
    scheduling:
      pool:
        size: 2                       # Threads do scheduler
      thread-name-prefix: tarefeiro-scheduler-
```

Para testes (intervalo mais curto):
```yaml
tarefeiro:
  automacao:
    intervalo-verificacao-ms: 10000   # 10 segundos
```

---

## p(╬ Ò ‸ Ó)q Bugs Corrigidos na v1.1

### 🐛 Bug 1 — `@Transactional` ignorado (Spring AOP bypass)
**Problema:** O `MotorAutomacao` chamava o método privado `processarEventosPorUtilizador()` internamente. O Spring AOP não intercepta chamadas internas ao mesmo bean, pelo que o `@Transactional` era silenciosamente ignorado — a transação nunca era criada.

**Solução:** Extraído para `EventoProcessadorService` — bean separado, Spring AOP funciona corretamente.

### 🐛 Bug 2 — Eventos sem regra acumulavam infinitamente
**Problema:** Eventos que não correspondiam a nenhuma regra nunca eram marcados como `processado = true`. Ficavam eternamente na fila, sendo reverificados a cada 60s sem propósito.

**Solução:** Após verificar todas as regras sem correspondência, o evento é agora marcado como processado com log de debug.

### 🐛 Bug 3 — Condição seed `REUNIAO` vs `REUNIAO_AGENDADA`
**Problema:** Os dados seed (V2) tinham `condicao_valor = 'REUNIAO'` mas o enum `TipoEvento` usa `REUNIAO_AGENDADA` como nome. A regra de checklist de reunião nunca disparava.

**Solução:** Migração V8 corrige o valor no banco: `UPDATE regras_automacao SET condicao_valor = 'REUNIAO_AGENDADA' WHERE condicao_valor = 'REUNIAO'`.

---

## 📊 Performance — Índices Adicionados (V8)

A migração V8 adicionou 3 índices compostos que aceleram as queries mais frequentes do motor:

```sql
-- Eventos pendentes por utilizador (query mais frequente do motor)
CREATE INDEX idx_eventos_utilizador_processado
    ON eventos(utilizador_id, processado, criado_em ASC)
    WHERE processado = FALSE;

-- Regras ativas por utilizador e prioridade
CREATE INDEX idx_regras_utilizador_ativa_prioridade
    ON regras_automacao(utilizador_id, ativa, prioridade DESC)
    WHERE ativa = TRUE;

-- Execuções por utilizador e estado (dashboard)
CREATE INDEX idx_execucoes_utilizador_estado
    ON execucoes_acao(utilizador_id, estado);
```