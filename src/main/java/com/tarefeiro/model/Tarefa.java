package com.tarefeiro.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "tarefas")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Tarefa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private UUID uuid;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "utilizador_id", nullable = false)
    private Utilizador utilizador;

    @Column(nullable = false, length = 300)
    private String titulo;

    @Column(columnDefinition = "TEXT")
    private String descricao;

    @Column(nullable = false, length = 50)
    @Builder.Default
    private String categoria = "GERAL";

    @Column(nullable = false, length = 20)
    @Builder.Default
    private String prioridade = "MEDIA";

    @Column(nullable = false, length = 30)
    @Builder.Default
    private String estado = "PENDENTE";

    @Column
    private LocalDate prazo;

    @Column(columnDefinition = "TEXT")
    private String notas;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private LocalDateTime criadoEm;

    @Column(name = "atualizado_em", nullable = false)
    private LocalDateTime atualizadoEm;

    @Column(name = "concluida_em")
    private LocalDateTime concluidaEm;

    @PrePersist
    protected void onCreate() {
        criadoEm = LocalDateTime.now();
        atualizadoEm = LocalDateTime.now();
        if (uuid == null) uuid = UUID.randomUUID();
    }

    @PreUpdate
    protected void onUpdate() {
        atualizadoEm = LocalDateTime.now();
    }

    public boolean isConcluida() {
        return "CONCLUIDA".equals(estado);
    }

    public boolean isAtrasada() {
        return prazo != null && prazo.isBefore(LocalDate.now()) && !"CONCLUIDA".equals(estado);
    }
}
