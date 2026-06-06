package com.tarefeiro.service.impl;

import com.tarefeiro.dto.TarefaDTO;
import com.tarefeiro.exception.ResourceNotFoundException;
import com.tarefeiro.model.Tarefa;
import com.tarefeiro.model.Utilizador;
import com.tarefeiro.repository.TarefaRepository;
import com.tarefeiro.repository.UtilizadorRepository;
import com.tarefeiro.service.TarefaService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class TarefaServiceImpl implements TarefaService {

    private final TarefaRepository repository;
    private final UtilizadorRepository utilizadorRepository;

    @Override
    public Tarefa criar(TarefaDTO dto, Long utilizadorId) {
        Utilizador u = utilizadorRepository.findById(utilizadorId)
            .orElseThrow(() -> new ResourceNotFoundException("Utilizador", utilizadorId));

        Tarefa t = Tarefa.builder()
            .utilizador(u)
            .titulo(dto.getTitulo())
            .descricao(dto.getDescricao())
            .categoria(dto.getCategoria() != null ? dto.getCategoria() : "GERAL")
            .prioridade(dto.getPrioridade() != null ? dto.getPrioridade() : "MEDIA")
            .estado("PENDENTE")
            .prazo(dto.getPrazo())
            .notas(dto.getNotas())
            .build();

        log.info("Criando tarefa '{}' para utilizador {}", dto.getTitulo(), utilizadorId);
        return repository.save(t);
    }

    @Override
    public Tarefa atualizar(Long id, TarefaDTO dto, Long utilizadorId) {
        Tarefa t = buscarPorId(id);
        if (!t.getUtilizador().getId().equals(utilizadorId))
            throw new SecurityException("Sem permissão.");

        t.setTitulo(dto.getTitulo());
        if (dto.getDescricao() != null) t.setDescricao(dto.getDescricao());
        if (dto.getCategoria() != null) t.setCategoria(dto.getCategoria());
        if (dto.getPrioridade() != null) t.setPrioridade(dto.getPrioridade());
        if (dto.getEstado() != null) t.setEstado(dto.getEstado());
        if (dto.getPrazo() != null) t.setPrazo(dto.getPrazo());
        if (dto.getNotas() != null) t.setNotas(dto.getNotas());

        return repository.save(t);
    }

    @Override
    public void excluir(Long id, Long utilizadorId) {
        Tarefa t = buscarPorId(id);
        if (!t.getUtilizador().getId().equals(utilizadorId))
            throw new SecurityException("Sem permissão.");
        repository.delete(t);
    }

    @Override
    @Transactional(readOnly = true)
    public Tarefa buscarPorId(Long id) {
        return repository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Tarefa", id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Tarefa> listarPorUtilizador(Long utilizadorId) {
        return repository.findByUtilizadorIdOrderByPrioridadeAscCriadoEmDesc(utilizadorId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Tarefa> listarPorCategoria(Long utilizadorId, String categoria) {
        return repository.findByUtilizadorIdAndCategoriaOrderByPrioridadeAscCriadoEmDesc(utilizadorId, categoria);
    }

    @Override
    public void concluir(Long id, Long utilizadorId) {
        Tarefa t = buscarPorId(id);
        if (!t.getUtilizador().getId().equals(utilizadorId))
            throw new SecurityException("Sem permissão.");
        t.setEstado("CONCLUIDA");
        t.setConcluidaEm(LocalDateTime.now());
        repository.save(t);
    }

    @Override
    public void alternarEstado(Long id, Long utilizadorId) {
        Tarefa t = buscarPorId(id);
        if (!t.getUtilizador().getId().equals(utilizadorId))
            throw new SecurityException("Sem permissão.");

        if ("CONCLUIDA".equals(t.getEstado())) {
            t.setEstado("PENDENTE");
            t.setConcluidaEm(null);
        } else {
            t.setEstado("CONCLUIDA");
            t.setConcluidaEm(LocalDateTime.now());
        }
        repository.save(t);
    }

    @Override
    @Transactional(readOnly = true)
    public long contarPendentes(Long utilizadorId) {
        return repository.countByUtilizadorIdAndEstado(utilizadorId, "PENDENTE");
    }
}
