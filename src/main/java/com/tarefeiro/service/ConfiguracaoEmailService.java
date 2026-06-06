package com.tarefeiro.service;

import com.tarefeiro.dto.ConfiguracaoEmailDTO;
import com.tarefeiro.model.ConfiguracaoEmail;

import java.util.Optional;

public interface ConfiguracaoEmailService {
    ConfiguracaoEmail guardar(ConfiguracaoEmailDTO dto, Long utilizadorId);
    Optional<ConfiguracaoEmail> buscarPorUtilizador(Long utilizadorId);
    void ativar(Long utilizadorId, boolean ativa);
    boolean testarLigacao(Long utilizadorId);
    ConfiguracaoEmailDTO obterDTO(Long utilizadorId);
}
