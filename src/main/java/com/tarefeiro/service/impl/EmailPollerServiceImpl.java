package com.tarefeiro.service.impl;

import com.tarefeiro.dto.EventoDTO;
import com.tarefeiro.dto.TarefaDTO;
import com.tarefeiro.model.ConfiguracaoEmail;
import com.tarefeiro.repository.ConfiguracaoEmailRepository;
import com.tarefeiro.service.EmailPollerService;
import com.tarefeiro.service.EventoService;
import com.tarefeiro.service.TarefaService;
import jakarta.mail.*;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.search.FlagTerm;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Properties;

/**
 * Implementação do EmailPollerService.
 *
 * Em vez de IMAP IDLE (ligação persistente, problemática em clouds/firewalls),
 * usa polling periódico via Jakarta Mail — simples, robusto, compatível com
 * Gmail, Outlook, Yahoo, iCloud e qualquer servidor IMAP padrão.
 *
 * Fluxo por utilizador:
 *  1. Ligar ao servidor IMAP com as credenciais configuradas.
 *  2. Abrir a pasta monitorada (padrão: INBOX).
 *  3. Buscar mensagens NÃO LIDAS (SEEN flag = false).
 *  4. Para cada email:
 *      a. Criar um Evento do tipo EMAIL_RECEBIDO.
 *      b. Marcar como VISTO no servidor (evitar reprocessamento).
 *      c. Se o assunto contiver palavras-chave, criar uma Tarefa automaticamente.
 *  5. Atualizar ultimo_scan e emails_processados.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class EmailPollerServiceImpl implements EmailPollerService {

    private final ConfiguracaoEmailRepository configRepo;
    private final EventoService eventoService;
    private final TarefaService tarefaService;

    // Palavras-chave que disparam criação automática de tarefa a partir de email
    private static final List<String> PALAVRAS_CHAVE_TAREFA = List.of(
        "urgente", "urgent", "prazo", "deadline", "ação necessária",
        "action required", "responder até", "importante", "important",
        "fatura", "invoice", "pagamento", "payment", "reembolso",
        "refund", "renovar", "renewal", "assinar", "sign"
    );

    /**
     * Agendado: corre a cada 5 minutos por defeito.
     * O intervalo real por utilizador é respeitado via ultimo_scan.
     */
    @Scheduled(fixedDelayString = "${tarefeiro.email.poller-intervalo-ms:300000}")
    @Override
    public void verificarTodosUtilizadores() {
        List<ConfiguracaoEmail> configs = configRepo.findAllAtivasComImap();

        if (configs.isEmpty()) {
            log.debug("EmailPoller: nenhuma configuração de email ativa com IMAP encontrada.");
            return;
        }

        log.info("EmailPoller: a verificar {} conta(s) de email.", configs.size());

        for (ConfiguracaoEmail cfg : configs) {
            // Respeitar o intervalo configurado pelo utilizador
            if (cfg.getUltimoScan() != null) {
                long minutosScan = Duration.between(cfg.getUltimoScan(), LocalDateTime.now()).toMinutes();
                long intervaloMin = cfg.getIntervaloVerificacaoMin() != null ? cfg.getIntervaloVerificacaoMin() : 5L;
                if (minutosScan < intervaloMin) {
                    log.debug("EmailPoller: utilizador {} — aguardar mais {}min.",
                        cfg.getUtilizador().getId(), intervaloMin - minutosScan);
                    continue;
                }
            }

            try {
                int processados = verificarUtilizador(cfg.getUtilizador().getId());
                log.info("EmailPoller: utilizador {} — {} email(s) processado(s).",
                    cfg.getUtilizador().getId(), processados);
            } catch (Exception e) {
                log.error("EmailPoller: erro ao verificar utilizador {}: {}",
                    cfg.getUtilizador().getId(), e.getMessage());
            }
        }
    }

    @Override
    @Transactional
    public int verificarUtilizador(Long utilizadorId) {
        ConfiguracaoEmail cfg = configRepo.findByUtilizadorId(utilizadorId).orElse(null);
        if (cfg == null || !Boolean.TRUE.equals(cfg.getAtiva())) {
            log.warn("EmailPoller: configuração não encontrada ou inativa para utilizador {}", utilizadorId);
            return 0;
        }
        if (cfg.getImapSenha() == null || cfg.getImapSenha().isBlank()) {
            log.warn("EmailPoller: senha IMAP não configurada para utilizador {}", utilizadorId);
            return 0;
        }

        int processados = 0;
        Store store = null;
        Folder folder = null;

        try {
            store = criarStore(cfg);
            store.connect(cfg.getImapHost(), cfg.getImapUsername(), cfg.getImapSenha());

            String pastaNome = cfg.getPastaMonitorada() != null ? cfg.getPastaMonitorada() : "INBOX";
            folder = store.getFolder(pastaNome);
            folder.open(Folder.READ_WRITE);

            // Buscar mensagens não lidas
            Message[] mensagens = folder.search(
                new FlagTerm(new Flags(Flags.Flag.SEEN), false)
            );

            log.info("EmailPoller: {} email(s) não lido(s) para utilizador {}", mensagens.length, utilizadorId);

            for (Message msg : mensagens) {
                try {
                    boolean criado = processarMensagem(msg, cfg, utilizadorId);
                    if (criado) {
                        // Marcar como lido no servidor para não reprocessar
                        msg.setFlag(Flags.Flag.SEEN, true);
                        processados++;
                    }
                } catch (Exception e) {
                    log.warn("EmailPoller: erro ao processar mensagem para utilizador {}: {}",
                        utilizadorId, e.getMessage());
                }
            }

            // Atualizar metadados de scan
            cfg.setUltimoScan(LocalDateTime.now());
            cfg.setEmailsProcessados(
                (cfg.getEmailsProcessados() != null ? cfg.getEmailsProcessados() : 0) + processados
            );
            configRepo.save(cfg);

        } catch (AuthenticationFailedException e) {
            log.error("EmailPoller: falha de autenticação IMAP para utilizador {} ({}): {}. " +
                      "Verifica as credenciais ou a palavra-passe de aplicação.",
                utilizadorId, cfg.getImapUsername(), e.getMessage());
        } catch (MessagingException e) {
            log.error("EmailPoller: erro IMAP para utilizador {}: {}", utilizadorId, e.getMessage());
        } finally {
            fecharRecursos(folder, store);
        }

        return processados;
    }

    // ── Criação de Session/Store ──────────────────────────────────────────

    private Store criarStore(ConfiguracaoEmail cfg) throws MessagingException {
        boolean usarSSL = Boolean.TRUE.equals(cfg.getUsarSSL());
        String protocol = usarSSL ? "imaps" : "imap";
        int porta = cfg.getImapPort() != null ? cfg.getImapPort() : (usarSSL ? 993 : 143);

        Properties props = new Properties();
        props.put("mail." + protocol + ".host", cfg.getImapHost());
        props.put("mail." + protocol + ".port", String.valueOf(porta));
        props.put("mail." + protocol + ".ssl.enable", String.valueOf(usarSSL));
        props.put("mail." + protocol + ".connectiontimeout", "15000");
        props.put("mail." + protocol + ".timeout", "15000");
        // Aceitar qualquer certificado SSL (útil para servidores self-signed)
        props.put("mail." + protocol + ".ssl.trust", "*");
        // STARTTLS para ligações não-SSL
        if (!usarSSL) {
            props.put("mail.imap.starttls.enable", "true");
        }

        Session session = Session.getInstance(props);
        return session.getStore(protocol);
    }

    // ── Processamento de mensagem ─────────────────────────────────────────

    private boolean processarMensagem(Message msg, ConfiguracaoEmail cfg, Long utilizadorId)
            throws MessagingException, IOException {

        String assunto = msg.getSubject();
        if (assunto == null || assunto.isBlank()) assunto = "(sem assunto)";

        String remetente = extrairRemetente(msg);
        String corpo = extrairCorpoTexto(msg);
        String corpoResumido = corpo != null
            ? corpo.substring(0, Math.min(corpo.length(), 500))
            : "";

        // Construir payload JSON com metadados
        String payloadJson = String.format(
            "{\"remetente\":\"%s\",\"assunto\":\"%s\",\"corpo\":\"%s\",\"fonte\":\"IMAP\",\"conta\":\"%s\"}",
            escaparJson(remetente),
            escaparJson(assunto),
            escaparJson(corpoResumido),
            escaparJson(cfg.getImapUsername())
        );

        // Criar Evento do tipo EMAIL_RECEBIDO
        EventoDTO eventoDTO = EventoDTO.builder()
            .tipo("EMAIL_RECEBIDO")
            .titulo("Email: " + assunto)
            .descricao("De: " + remetente
                + (corpoResumido.isBlank() ? "" : "\n\n" + corpoResumido.substring(0, Math.min(corpoResumido.length(), 200))))
            .fonte(remetente)
            .payload(payloadJson)
            .build();

        eventoService.criar(eventoDTO, utilizadorId);
        log.debug("EmailPoller: evento EMAIL_RECEBIDO criado — assunto='{}', de='{}'", assunto, remetente);

        // Criação automática de Tarefa se o assunto contiver palavras-chave
        String assuntoLower = assunto.toLowerCase();
        boolean precisaTarefa = PALAVRAS_CHAVE_TAREFA.stream().anyMatch(assuntoLower::contains);

        if (precisaTarefa) {
            String prioridade = (assuntoLower.contains("urgente") || assuntoLower.contains("urgent"))
                ? "ALTA" : "MEDIA";

            TarefaDTO tarefaDTO = TarefaDTO.builder()
                .titulo("📧 " + assunto)
                .descricao("Email automático de: " + remetente
                    + (corpoResumido.isBlank() ? "" : "\n\n" + corpoResumido))
                .categoria("GERAL")
                .prioridade(prioridade)
                .estado("PENDENTE")
                .build();

            tarefaService.criar(tarefaDTO, utilizadorId);
            log.info("EmailPoller: tarefa criada automaticamente para email '{}' (prioridade={})",
                assunto, prioridade);
        }

        return true;
    }

    // ── Extração de conteúdo ──────────────────────────────────────────────

    private String extrairRemetente(Message msg) {
        try {
            Address[] from = msg.getFrom();
            if (from != null && from.length > 0) {
                if (from[0] instanceof InternetAddress ia) {
                    return ia.getAddress() != null ? ia.getAddress() : ia.toString();
                }
                return from[0].toString();
            }
        } catch (MessagingException e) {
            log.warn("EmailPoller: não foi possível extrair remetente: {}", e.getMessage());
        }
        return "desconhecido";
    }

    private String extrairCorpoTexto(Part part) throws MessagingException, IOException {
        Object content = part.getContent();
        if (content instanceof String s) {
            // Remover tags HTML simples se for text/html
            String tipo = part.getContentType().toLowerCase();
            if (tipo.startsWith("text/html")) {
                return s.replaceAll("<[^>]+>", " ").replaceAll("\\s+", " ").trim();
            }
            return s;
        }
        if (content instanceof Multipart mp) {
            return extrairTextoDeMultipart(mp);
        }
        return "";
    }

    private String extrairTextoDeMultipart(Multipart mp) throws MessagingException, IOException {
        // Preferir text/plain; fallback para text/html
        String textoPlain = null;
        String textoHtml = null;

        for (int i = 0; i < mp.getCount(); i++) {
            BodyPart bodyPart = mp.getBodyPart(i);
            String tipo = bodyPart.getContentType() != null ? bodyPart.getContentType().toLowerCase() : "";

            if (tipo.startsWith("text/plain") && textoPlain == null) {
                textoPlain = bodyPart.getContent().toString();
            } else if (tipo.startsWith("text/html") && textoHtml == null) {
                String html = bodyPart.getContent().toString();
                textoHtml = html.replaceAll("<[^>]+>", " ").replaceAll("\\s+", " ").trim();
            } else if (tipo.startsWith("multipart/")) {
                Object sub = bodyPart.getContent();
                if (sub instanceof Multipart subMp) {
                    String resultado = extrairTextoDeMultipart(subMp);
                    if (resultado != null && !resultado.isBlank() && textoPlain == null) {
                        textoPlain = resultado;
                    }
                }
            }
        }

        return textoPlain != null ? textoPlain : (textoHtml != null ? textoHtml : "");
    }

    // ── Utilitários ───────────────────────────────────────────────────────

    private String escaparJson(String texto) {
        if (texto == null) return "";
        return texto
            .replace("\\", "\\\\")
            .replace("\"", "\\\"")
            .replace("\n", "\\n")
            .replace("\r", "")
            .replace("\t", " ");
    }

    private void fecharRecursos(Folder folder, Store store) {
        try {
            if (folder != null && folder.isOpen()) folder.close(false);
        } catch (Exception e) {
            log.warn("EmailPoller: erro ao fechar pasta IMAP: {}", e.getMessage());
        }
        try {
            if (store != null && store.isConnected()) store.close();
        } catch (Exception e) {
            log.warn("EmailPoller: erro ao fechar store IMAP: {}", e.getMessage());
        }
    }
}
