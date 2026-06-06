package com.tarefeiro.service.impl;

import com.tarefeiro.dto.DashboardDTO;
import com.tarefeiro.dto.ExecucaoAcaoDTO;
import com.tarefeiro.enums.EstadoExecucao;
import com.tarefeiro.exception.ResourceNotFoundException;
import com.tarefeiro.model.ExecucaoAcao;
import com.tarefeiro.repository.*;
import com.tarefeiro.service.ExecucaoAcaoService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ExecucaoAcaoServiceImpl implements ExecucaoAcaoService {

    private final ExecucaoAcaoRepository execucaoRepository;
    private final RegraAutomacaoRepository regraRepository;
    private final EventoRepository eventoRepository;

    @Override
    @Transactional(readOnly = true)
    public ExecucaoAcao buscarPorId(Long id) {
        return execucaoRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Execução", id));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ExecucaoAcao> listarPorUtilizador(Long uid, Pageable pageable) {
        return execucaoRepository.findByUtilizadorIdOrderByIniciadoEmDesc(uid, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ExecucaoAcaoDTO> buscarRecentes(Long uid, int limite) {
        return execucaoRepository.findRecentes(uid, PageRequest.of(0, limite)).stream()
            .map(this::toDTO)
            .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public DashboardDTO obterDashboard(Long uid) {
        long sucesso = execucaoRepository.countByUtilizadorIdAndEstado(uid, EstadoExecucao.SUCESSO);
        long falha   = execucaoRepository.countByUtilizadorIdAndEstado(uid, EstadoExecucao.FALHA);

        return DashboardDTO.builder()
            .totalRegras(regraRepository.countByUtilizadorId(uid))
            .regrasAtivas(regraRepository.countByUtilizadorIdAndAtivaTrue(uid))
            .totalEventos(eventoRepository.countByUtilizadorId(uid))
            .eventosPendentes(eventoRepository.countByUtilizadorIdAndProcessadoFalse(uid))
            .totalExecucoes(sucesso + falha)
            .execucoesSucesso(sucesso)
            .execucoesFalha(falha)
            .execucoesRecentes(buscarRecentes(uid, 5))
            .build();
    }

    // PÚBLICO — usado no ExecucaoController para evitar LazyInitializationException
    // DEVE ser chamado dentro de @Transactional ou dentro de uma sessão ativa
    @Override
    @Transactional(readOnly = true)
    public ExecucaoAcaoDTO toDTO(ExecucaoAcao e) {
        String regraNome = null;
        String acaoTipo  = null;
        Long   regraId   = null;
        try {
            if (e.getRegra() != null) {
                regraNome = e.getRegra().getNome();
                acaoTipo  = e.getRegra().getAcaoTipo();
                regraId   = e.getRegra().getId();
            }
        } catch (Exception ex) {
            log.warn("Não foi possível carregar regra para execução {}: {}", e.getId(), ex.getMessage());
        }

        Long eventoId = null;
        try {
            if (e.getEvento() != null) eventoId = e.getEvento().getId();
        } catch (Exception ex) {
            log.warn("Não foi possível carregar evento para execução {}", e.getId());
        }

        return ExecucaoAcaoDTO.builder()
            .id(e.getId())
            .uuid(e.getUuid())
            .regraNome(regraNome != null ? regraNome : "—")
            .acaoTipo(acaoTipo != null ? acaoTipo : "—")
            .estado(e.getEstado())
            .resultado(e.getResultado())
            .erroDetalhes(e.getErroDetalhes())
            .duracaoMs(e.getDuracaoMs())
            .tentativas(e.getTentativas())
            .iniciadoEm(e.getIniciadoEm())
            .concluidoEm(e.getConcluidoEm())
            .regraId(regraId)
            .eventoId(eventoId)
            .build();
    }
}
