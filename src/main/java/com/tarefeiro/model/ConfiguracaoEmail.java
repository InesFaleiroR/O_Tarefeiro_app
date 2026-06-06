package com.tarefeiro.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "configuracoes_email")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ConfiguracaoEmail {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "utilizador_id", nullable = false, unique = true)
    private Utilizador utilizador;

    @Column(name = "imap_host")
    private String imapHost;

    @Column(name = "imap_port")
    @Builder.Default
    private Integer imapPort = 993;

    @Column(name = "usar_ssl")
    @Builder.Default
    private Boolean usarSSL = true;

    @Column(name = "imap_username")
    private String imapUsername;

    @Column(name = "imap_senha")
    private String imapSenha;

    @Column(name = "pasta_monitorada")
    @Builder.Default
    private String pastaMonitorada = "INBOX";

    @Column(name = "smtp_host")
    private String smtpHost;

    @Column(name = "smtp_port")
    @Builder.Default
    private Integer smtpPort = 587;

    @Column(name = "smtp_username")
    private String smtpUsername;

    @Column(name = "smtp_senha")
    private String smtpSenha;

    @Column(nullable = false)
    @Builder.Default
    private Boolean ativa = false;

    @Column(name = "intervalo_verificacao_min")
    @Builder.Default
    private Integer intervaloVerificacaoMin = 5;

    @Column(name = "ultimo_scan")
    private LocalDateTime ultimoScan;

    @Column(name = "emails_processados")
    @Builder.Default
    private Integer emailsProcessados = 0;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private LocalDateTime criadoEm;

    @Column(name = "atualizado_em", nullable = false)
    private LocalDateTime atualizadoEm;

    @PrePersist
    protected void onCreate() {
        criadoEm = LocalDateTime.now();
        atualizadoEm = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        atualizadoEm = LocalDateTime.now();
    }
}
