package com.tarefeiro.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.time.LocalDate;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class TarefaDTO {
    private Long id;

    @NotBlank(message = "O título é obrigatório")
    @Size(min = 2, max = 300, message = "O título deve ter entre 2 e 300 caracteres")
    private String titulo;

    private String descricao;
    private String categoria;
    private String prioridade;
    private String estado;
    private LocalDate prazo;
    private String notas;
}
