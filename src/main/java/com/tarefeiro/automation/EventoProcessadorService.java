package com.tarefeiro.automation;

import com.tarefeiro.enums.EstadoExecucao;
import com.tarefeiro.model.Evento;
import com.tarefeiro.model.ExecucaoAcao;
import com.tarefeiro.model.RegraAutomacao;
import com.tarefeiro.model.Utilizador;
import com.tarefeiro.repository.ExecucaoAcaoRepository;
import com.tarefeiro.repository.RegraAutomacaoRepository;
import com.tarefeiro.service.EventoService;
import com.tarefeiro.service.NotificacaoService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Serviço isolado para processar eventos de um utilizador numa transação própria.
 * Separado do MotorAutomacao para que o @Transactional de Spring AOP funcione
 * correctamente (AOP não intercepta chamadas internas ao mesmo bean).
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class EventoProcessadorService {

    private final EventoService eventoService;
    private final RegraAutomacaoRepository regraRepository;
    private final ExecucaoAcaoRepository execucaoRepository;
    private final RegraExecutor regraExecutor;
    private final NotificacaoService notificacaoService;

    /**
     * Processa todos os eventos pendentes de um utilizador numa transação isolada.
     * Se falhar, apenas afeta este utilizador — os restantes não são impactados.
     */
    @Transactional
    public void processarPorUtilizador(Utilizador utilizador) {
        List<Evento> eventosPendentes = eventoService.listarNaoProcessados(utilizador.getId());
        if (eventosPendentes.isEmpty()) return;

        List<RegraAutomacao> regrasAtivas = regraRepository.findRegrasAtivasOrdenadas(utilizador.getId());

        for (Evento evento : eventosPendentes) {
            boolean regraEncontrada = false;

            if (!regrasAtivas.isEmpty()) {
                for (RegraAutomacao regra : regrasAtivas) {
                    if (condicaoCorresponde(regra, evento)) {
                        executarAcao(regra, evento, utilizador);
                        eventoService.marcarProcessado(evento.getId());
                        regraEncontrada = true;
                        break;
                    }
                }
            }

            if (!regraEncontrada) {
                // Nenhuma regra ativa correspondeu. Marcar como processado para não
                // acumular indefinidamente na fila de pendentes.
                log.debug("Nenhuma regra correspondeu ao evento '{}' (id={}). A marcar como processado.",
                    evento.getTitulo(), evento.getId());
                eventoService.marcarProcessado(evento.getId());
            }
        }
    }

    private boolean condicaoCorresponde(RegraAutomacao regra, Evento evento) {
        String tipo      = evento.getTipo() != null ? evento.getTipo().toUpperCase() : "";
        String titulo    = evento.getTitulo() != null ? evento.getTitulo().toLowerCase() : "";
        String fonte     = evento.getFonte() != null ? evento.getFonte().toLowerCase() : "";
        String descricao = evento.getDescricao() != null ? evento.getDescricao().toLowerCase() : "";
        String payload   = evento.getPayload() != null ? evento.getPayload().toString().toLowerCase() : "";

        String textoCompleto = titulo + " " + fonte + " " + descricao + " " + payload;

        String condicaoValor = regra.getCondicaoValor() != null ? regra.getCondicaoValor().toLowerCase() : "";
        String[] termos = condicaoValor.split(",");

        return switch (regra.getCondicaoTipo()) {

            case "EMAIL_ASSUNTO_CONTEM" -> {
                if (!"EMAIL_RECEBIDO".equals(tipo)) yield false;
                for (String termo : termos) {
                    if (titulo.contains(termo.trim()) || payload.contains(termo.trim())) yield true;
                }
                yield false;
            }

            case "EMAIL_REMETENTE_CONTEM" -> {
                if (!"EMAIL_RECEBIDO".equals(tipo)) yield false;
                for (String termo : termos) {
                    String t = termo.trim();
                    if (fonte.contains(t) || payload.contains(t) || textoCompleto.contains(t)) yield true;
                }
                yield false;
            }

            case "EMAIL_PRIORIDADE" -> {
                if (!"EMAIL_RECEBIDO".equals(tipo)) yield false;
                for (String termo : termos) {
                    if (payload.contains(termo.trim())) yield true;
                }
                yield false;
            }

            case "LINK_DOMINIO_CONTEM" -> {
                if (!"LINK_PARTILHADO".equals(tipo)) yield false;
                for (String dominio : termos) {
                    if (payload.contains(dominio.trim()) || fonte.contains(dominio.trim())) yield true;
                }
                yield false;
            }

            case "LINK_TITULO_CONTEM" -> {
                if (!"LINK_PARTILHADO".equals(tipo)) yield false;
                for (String termo : termos) {
                    if (titulo.contains(termo.trim()) || payload.contains(termo.trim())) yield true;
                }
                yield false;
            }

            case "EVENTO_TIPO" -> condicaoValor.equalsIgnoreCase(tipo);

            case "SEMPRE" -> true;

            default -> {
                log.warn("Tipo de condição desconhecido: '{}' — regra '{}' ignorada",
                    regra.getCondicaoTipo(), regra.getNome());
                yield false;
            }
        };
    }

    private void executarAcao(RegraAutomacao regra, Evento evento, Utilizador utilizador) {
        Map<String, Object> metadata = new HashMap<>();
        metadata.put("regraId", regra.getId());
        metadata.put("regraNome", regra.getNome());
        metadata.put("eventoId", evento.getId());
        metadata.put("eventoTipo", evento.getTipo());
        metadata.put("utilizadorId", utilizador.getId());
        metadata.put("executadoEm", LocalDateTime.now().toString());
        metadata.put("estado", "EXECUTANDO");

        ExecucaoAcao execucao = ExecucaoAcao.builder()
            .regra(regra)
            .evento(evento)
            .utilizador(utilizador)
            .estado(EstadoExecucao.EXECUTANDO)
            .metadata(metadata)
            .build();

        execucaoRepository.save(execucao);

        long inicio = System.currentTimeMillis();
        try {
            String resultado = regraExecutor.executar(regra, evento);
            long duracao = System.currentTimeMillis() - inicio;

            execucao.marcarSucesso(resultado, duracao);
            execucao.getMetadata().put("resultado", resultado);
            execucao.getMetadata().put("duracaoMs", duracao);

            regra.incrementarExecucoes();
            regraRepository.save(regra);

            log.info("Regra '{}' executada com sucesso para utilizador {}", regra.getNome(), utilizador.getId());

        } catch (Exception e) {
            execucao.marcarFalha(e.getMessage());
            execucao.getMetadata().put("erro", e.getMessage());
            log.error("Falha na execução da regra '{}': {}", regra.getNome(), e.getMessage(), e);

            notificacaoService.criar(
                utilizador.getId(),
                "Falha na automação: " + regra.getNome(),
                "A regra falhou: " + e.getMessage(),
                "ERRO"
            );
        }

        execucaoRepository.save(execucao);
    }
}
