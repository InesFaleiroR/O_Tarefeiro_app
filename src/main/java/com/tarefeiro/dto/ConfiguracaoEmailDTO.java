package com.tarefeiro.dto;

import lombok.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class ConfiguracaoEmailDTO {
    private Long id;
    private String imapHost;
    private Integer imapPort;
    private Boolean usarSSL;
    private String imapUsername;
    private String imapSenha;
    private String pastaMonitorada;
    private String smtpHost;
    private Integer smtpPort;
    private String smtpUsername;
    private String smtpSenha;
    private Boolean ativa;
    private Integer intervaloVerificacaoMin;
}
