package com.tarefeiro.automation;

import com.tarefeiro.model.Utilizador;
import com.tarefeiro.repository.UtilizadorRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Motor de automação: agenda a verificação periódica de eventos pendentes.
 * Delega o processamento de cada utilizador ao EventoProcessadorService,
 * que executa cada utilizador numa transação isolada.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class MotorAutomacao {

    private final UtilizadorRepository utilizadorRepository;
    private final EventoProcessadorService eventoProcessadorService;

    @Scheduled(fixedDelayString = "${tarefeiro.automacao.intervalo-verificacao-ms:60000}")
    public void processarEventosPendentes() {
        try {
            log.debug("Motor de automação: verificando eventos pendentes...");
            List<Utilizador> utilizadores = utilizadorRepository.findAllAtivos();
            if (utilizadores.isEmpty()) return;

            for (Utilizador utilizador : utilizadores) {
                try {
                    eventoProcessadorService.processarPorUtilizador(utilizador);
                } catch (Exception e) {
                    log.error("Erro ao processar utilizador {}: {}", utilizador.getId(), e.getMessage(), e);
                }
            }
        } catch (Exception e) {
            log.error("Erro geral no motor de automação: {}", e.getMessage(), e);
        }
    }
}
