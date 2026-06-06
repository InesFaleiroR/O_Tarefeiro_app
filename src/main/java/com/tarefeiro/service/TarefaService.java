package com.tarefeiro.service;

import com.tarefeiro.dto.TarefaDTO;
import com.tarefeiro.model.Tarefa;

import java.util.List;

public interface TarefaService {
    Tarefa criar(TarefaDTO dto, Long utilizadorId);
    Tarefa atualizar(Long id, TarefaDTO dto, Long utilizadorId);
    void excluir(Long id, Long utilizadorId);
    Tarefa buscarPorId(Long id);
    List<Tarefa> listarPorUtilizador(Long utilizadorId);
    List<Tarefa> listarPorCategoria(Long utilizadorId, String categoria);
    void concluir(Long id, Long utilizadorId);
    void alternarEstado(Long id, Long utilizadorId);
    long contarPendentes(Long utilizadorId);
}
