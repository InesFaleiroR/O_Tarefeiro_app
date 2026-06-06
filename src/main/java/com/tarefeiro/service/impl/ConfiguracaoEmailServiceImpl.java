package com.tarefeiro.service.impl;

import com.tarefeiro.dto.ConfiguracaoEmailDTO;
import com.tarefeiro.exception.ResourceNotFoundException;
import com.tarefeiro.model.ConfiguracaoEmail;
import com.tarefeiro.model.Utilizador;
import com.tarefeiro.repository.ConfiguracaoEmailRepository;
import com.tarefeiro.repository.UtilizadorRepository;
import com.tarefeiro.service.ConfiguracaoEmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.Properties;
import jakarta.mail.Session;
import jakarta.mail.Store;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class ConfiguracaoEmailServiceImpl implements ConfiguracaoEmailService {

    private final ConfiguracaoEmailRepository repository;
    private final UtilizadorRepository utilizadorRepository;

    @Override
    public ConfiguracaoEmail guardar(ConfiguracaoEmailDTO dto, Long utilizadorId) {
        Utilizador u = utilizadorRepository.findById(utilizadorId)
            .orElseThrow(() -> new ResourceNotFoundException("Utilizador", utilizadorId));

        ConfiguracaoEmail config = repository.findByUtilizadorId(utilizadorId)
            .orElse(ConfiguracaoEmail.builder().utilizador(u).build());

        if (dto.getImapHost() != null) config.setImapHost(dto.getImapHost().trim());
        if (dto.getImapPort() != null) config.setImapPort(dto.getImapPort());
        if (dto.getUsarSSL() != null) config.setUsarSSL(dto.getUsarSSL());
        if (dto.getImapUsername() != null) config.setImapUsername(dto.getImapUsername().trim());
        if (dto.getImapSenha() != null && !dto.getImapSenha().isBlank()) config.setImapSenha(dto.getImapSenha());
        if (dto.getPastaMonitorada() != null) config.setPastaMonitorada(dto.getPastaMonitorada().trim());
        if (dto.getSmtpHost() != null) config.setSmtpHost(dto.getSmtpHost().trim());
        if (dto.getSmtpPort() != null) config.setSmtpPort(dto.getSmtpPort());
        if (dto.getSmtpUsername() != null) config.setSmtpUsername(dto.getSmtpUsername().trim());
        if (dto.getSmtpSenha() != null && !dto.getSmtpSenha().isBlank()) config.setSmtpSenha(dto.getSmtpSenha());
        if (dto.getAtiva() != null) config.setAtiva(dto.getAtiva());
        if (dto.getIntervaloVerificacaoMin() != null) config.setIntervaloVerificacaoMin(dto.getIntervaloVerificacaoMin());

        log.info("Guardando configuração de email para utilizador {}", utilizadorId);
        return repository.save(config);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ConfiguracaoEmail> buscarPorUtilizador(Long utilizadorId) {
        return repository.findByUtilizadorId(utilizadorId);
    }

    @Override
    public void ativar(Long utilizadorId, boolean ativa) {
        repository.findByUtilizadorId(utilizadorId).ifPresent(c -> {
            c.setAtiva(ativa);
            repository.save(c);
            log.info("Email config {} para utilizador {}", ativa ? "ativada" : "desativada", utilizadorId);
        });
    }

    @Override
    public boolean testarLigacao(Long utilizadorId) {
        Optional<ConfiguracaoEmail> optConfig = repository.findByUtilizadorId(utilizadorId);
        if (optConfig.isEmpty()) return false;

        ConfiguracaoEmail cfg = optConfig.get();
        if (cfg.getImapHost() == null || cfg.getImapUsername() == null || cfg.getImapSenha() == null) {
            return false;
        }

        try {
            Properties props = new Properties();
            String protocol = cfg.getUsarSSL() != null && cfg.getUsarSSL() ? "imaps" : "imap";
            props.put("mail." + protocol + ".host", cfg.getImapHost());
            props.put("mail." + protocol + ".port", String.valueOf(cfg.getImapPort() != null ? cfg.getImapPort() : 993));
            props.put("mail." + protocol + ".ssl.enable", cfg.getUsarSSL() != null && cfg.getUsarSSL() ? "true" : "false");
            props.put("mail." + protocol + ".connectiontimeout", "5000");
            props.put("mail." + protocol + ".timeout", "5000");

            Session session = Session.getInstance(props);
            try (Store store = session.getStore(protocol)) {
                store.connect(cfg.getImapHost(), cfg.getImapUsername(), cfg.getImapSenha());
                log.info("Ligação IMAP testada com sucesso para utilizador {}", utilizadorId);
                return true;
            }
        } catch (Exception e) {
            log.warn("Falha no teste de ligação IMAP para utilizador {}: {}", utilizadorId, e.getMessage());
            return false;
        }
    }

    @Override
    @Transactional(readOnly = true)
    public ConfiguracaoEmailDTO obterDTO(Long utilizadorId) {
        return repository.findByUtilizadorId(utilizadorId)
            .map(c -> ConfiguracaoEmailDTO.builder()
                .id(c.getId())
                .imapHost(c.getImapHost())
                .imapPort(c.getImapPort())
                .usarSSL(c.getUsarSSL())
                .imapUsername(c.getImapUsername())
                .pastaMonitorada(c.getPastaMonitorada())
                .smtpHost(c.getSmtpHost())
                .smtpPort(c.getSmtpPort())
                .smtpUsername(c.getSmtpUsername())
                .ativa(c.getAtiva())
                .intervaloVerificacaoMin(c.getIntervaloVerificacaoMin())
                .build())
            .orElse(ConfiguracaoEmailDTO.builder()
                .imapPort(993).smtpPort(587).usarSSL(true)
                .pastaMonitorada("INBOX").intervaloVerificacaoMin(5)
                .ativa(false).build());
    }
}
