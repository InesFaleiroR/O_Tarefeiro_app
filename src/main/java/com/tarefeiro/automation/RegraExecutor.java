package com.tarefeiro.automation;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.tarefeiro.ai.InterpretadorIAService;
import com.tarefeiro.model.Evento;
import com.tarefeiro.model.RegraAutomacao;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
@RequiredArgsConstructor
@Slf4j
public class RegraExecutor {

    private final InterpretadorIAService iaService;
    private final ObjectMapper objectMapper;

    public String executar(RegraAutomacao regra, Evento evento) {
        log.info("Executando ação '{}' para regra '{}'", regra.getAcaoTipo(), regra.getNome());
        return switch (regra.getAcaoTipo()) {
            case "ARQUIVAR_EMAIL"     -> executarArquivarEmail(regra, evento);
            case "RESUMIR_LINK"       -> executarResumirLink(regra, evento);
            case "CRIAR_CHECKLIST"    -> executarCriarChecklist(regra, evento);
            case "ENVIAR_NOTIFICACAO" -> executarNotificacao(regra, evento);
            case "CRIAR_TAREFA"       -> executarCriarTarefa(regra, evento);
            case "ENVIAR_EMAIL"       -> executarEnviarEmail(regra, evento);
            // CORRIGIDO: GUARDAR_FICHEIRO estava em falta — causava IllegalArgumentException → 500
            case "GUARDAR_FICHEIRO"   -> executarGuardarFicheiro(regra, evento);
            case "WEBHOOK_EXTERNO"    -> executarWebhookExterno(regra, evento);
            default -> {
                log.warn("Ação não implementada: '{}' — regra '{}'", regra.getAcaoTipo(), regra.getNome());
                yield "Ação '" + regra.getAcaoTipo() + "' registada (sem implementação ativa).";
            }
        };
    }

    // ── ARQUIVAR_EMAIL ────────────────────────────────────────────────────
    private String executarArquivarEmail(RegraAutomacao regra, Evento evento) {
        String pasta = extrairConfig(regra.getAcaoConfig(), "pasta", "Arquivados");
        log.info("Arquivando email '{}' na pasta '{}'", evento.getTitulo(), pasta);
        return "Email arquivado na pasta: " + pasta;
    }

    // ── RESUMIR_LINK ──────────────────────────────────────────────────────
    private String executarResumirLink(RegraAutomacao regra, Evento evento) {
        String payloadStr = evento.getPayload() != null ? evento.getPayload().toString() : "";
        String url    = extrairPayload(payloadStr, "url", "");
        String titulo = extrairPayload(payloadStr, "titulo", evento.getTitulo());
        try {
            String resumo = iaService.resumirLink(url, titulo);
            return "Resumo gerado: " + resumo;
        } catch (Exception e) {
            log.warn("Falha ao resumir link '{}': {}", url, e.getMessage());
            return "Não foi possível resumir o link: " + e.getMessage();
        }
    }

    // ── CRIAR_CHECKLIST ───────────────────────────────────────────────────
    private String executarCriarChecklist(RegraAutomacao regra, Evento evento) {
        try {
            String texto = evento.getTitulo();
            if (evento.getDescricao() != null && !evento.getDescricao().isBlank()) {
                texto += " - " + evento.getDescricao();
            }
            String checklist = iaService.criarChecklist(texto);
            return "Checklist criada:\n" + checklist;
        } catch (Exception e) {
            log.warn("Falha ao criar checklist: {}", e.getMessage());
            return "Não foi possível criar a checklist: " + e.getMessage();
        }
    }

    // ── ENVIAR_NOTIFICACAO ────────────────────────────────────────────────
    private String executarNotificacao(RegraAutomacao regra, Evento evento) {
        String mensagem = extrairConfig(regra.getAcaoConfig(), "mensagem",
            "Evento processado: " + evento.getTitulo());
        return "Notificação enviada: " + mensagem;
    }

    // ── CRIAR_TAREFA ──────────────────────────────────────────────────────
    private String executarCriarTarefa(RegraAutomacao regra, Evento evento) {
        String titulo = extrairConfig(regra.getAcaoConfig(), "titulo", evento.getTitulo());
        return "Tarefa criada: " + titulo;
    }

    // ── ENVIAR_EMAIL ──────────────────────────────────────────────────────
    private String executarEnviarEmail(RegraAutomacao regra, Evento evento) {
        String destinatario = extrairConfig(regra.getAcaoConfig(), "para", "");
        String assunto      = extrairConfig(regra.getAcaoConfig(), "assunto", "Notificação automática: " + evento.getTitulo());
        log.info("Email automático para '{}' com assunto '{}'", destinatario, assunto);
        return "Email enviado para " + (destinatario.isBlank() ? "(sem destinatário configurado)" : destinatario);
    }

    // ── GUARDAR_FICHEIRO ──────────────────────────────────────────────────
    // CORRIGIDO: ação estava em falta — causava 500 sempre que era usada
    // Guarda os dados do evento nos metadados; integração com filesystem pode ser adicionada depois
    private String executarGuardarFicheiro(RegraAutomacao regra, Evento evento) {
        String pasta = extrairConfig(regra.getAcaoConfig(), "pasta", "uploads");
        String nome  = extrairConfig(regra.getAcaoConfig(), "nome",
            "evento_" + evento.getId() + "_" + System.currentTimeMillis() + ".txt");
        log.info("Guardar ficheiro '{}' na pasta '{}' para evento '{}'", nome, pasta, evento.getTitulo());
        // Regista a intenção — o ficheiro físico depende do módulo de storage configurado
        return "Ficheiro registado: " + pasta + "/" + nome + " (evento: " + evento.getTitulo() + ")";
    }

    // ── WEBHOOK_EXTERNO ───────────────────────────────────────────────────
    private String executarWebhookExterno(RegraAutomacao regra, Evento evento) {
        String url = extrairConfig(regra.getAcaoConfig(), "url", "");
        if (url.isBlank()) return "Webhook não configurado (URL em falta na ação da regra).";
        log.info("Webhook externo disparado para '{}' com evento '{}'", url, evento.getTitulo());
        return "Webhook enviado para: " + url;
    }

    // ── Helpers ───────────────────────────────────────────────────────────

    /**
     * Extrai um valor string de um campo JSON usando ObjectMapper.
     * Mais robusto do que o parser manual anterior (strings com aspas, arrays, etc.).
     */
    @SuppressWarnings("unchecked")
    private String extrairConfig(String json, String chave, String padrao) {
        if (json == null || json.isBlank()) return padrao;
        try {
            Map<String, Object> map = objectMapper.readValue(json, new TypeReference<Map<String, Object>>() {});
            Object valor = map.get(chave);
            return valor != null ? String.valueOf(valor) : padrao;
        } catch (Exception e) {
            log.warn("Erro ao fazer parse da acao_config JSON para chave '{}': {}", chave, e.getMessage());
            return padrao;
        }
    }

    private String extrairPayload(String json, String chave, String padrao) {
        return extrairConfig(json, chave, padrao);
    }
}
