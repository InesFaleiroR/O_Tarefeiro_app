-- ====================================================
-- V8 — Correções das condições de regras seed
--      e índice composto para performance
-- ====================================================

-- Corrigir condição EVENTO_TIPO: "REUNIAO" → "REUNIAO_AGENDADA"
-- O TipoEvento.name() devolve "REUNIAO_AGENDADA" mas o seed usava "REUNIAO"
UPDATE regras_automacao
SET condicao_valor = 'REUNIAO_AGENDADA'
WHERE condicao_tipo = 'EVENTO_TIPO'
  AND condicao_valor = 'REUNIAO';

-- Índice composto para a query mais frequente do motor de automação:
-- findByUtilizadorIdAndProcessadoFalseOrderByCriadoEmAsc
CREATE INDEX IF NOT EXISTS idx_eventos_utilizador_processado
    ON eventos(utilizador_id, processado, criado_em ASC)
    WHERE processado = FALSE;

-- Índice composto em regras_automacao para a query findRegrasAtivasOrdenadas
CREATE INDEX IF NOT EXISTS idx_regras_utilizador_ativa_prioridade
    ON regras_automacao(utilizador_id, ativa, prioridade DESC)
    WHERE ativa = TRUE;

-- Índice em execucoes_acao para countByUtilizadorIdAndEstado (usado no dashboard)
CREATE INDEX IF NOT EXISTS idx_execucoes_utilizador_estado
    ON execucoes_acao(utilizador_id, estado);
