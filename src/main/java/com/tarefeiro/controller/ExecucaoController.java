package com.tarefeiro.controller;

import com.tarefeiro.dto.ExecucaoAcaoDTO;
import com.tarefeiro.model.ExecucaoAcao;
import com.tarefeiro.model.Utilizador;
import com.tarefeiro.service.ExecucaoAcaoService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/execucoes")
@RequiredArgsConstructor
@Slf4j
public class ExecucaoController {

    private final ExecucaoAcaoService execucaoService;

    @GetMapping
    public String listar(@AuthenticationPrincipal Utilizador u,
                         @RequestParam(defaultValue = "0") int page,
                         Model model) {
        // CORRIGIDO: converter Page<ExecucaoAcao> → Page<ExecucaoAcaoDTO>
        // porque o template usa ex.regraNome, ex.acaoTipo (campos do DTO)
        PageRequest pageable = PageRequest.of(page, 20);
        Page<ExecucaoAcao> paginaEntidades = execucaoService.listarPorUtilizador(u.getId(), pageable);

        List<ExecucaoAcaoDTO> dtos = paginaEntidades.getContent().stream()
            .map(execucaoService::toDTO)
            .collect(Collectors.toList());

        Page<ExecucaoAcaoDTO> paginaDTOs = new PageImpl<>(dtos, pageable, paginaEntidades.getTotalElements());

        model.addAttribute("execucoes", paginaDTOs);
        model.addAttribute("page", page);
        model.addAttribute("utilizador", u);
        return "execucoes/listaexecucoes";
    }

    @GetMapping("/{id}")
    public String detalhe(@PathVariable Long id,
                          @AuthenticationPrincipal Utilizador u,
                          Model model) {
        // CORRIGIDO: passar DTO em vez de entidade — template usa regraNome, acaoTipo, erroDetalhes
        try {
            ExecucaoAcaoDTO dto = execucaoService.toDTO(execucaoService.buscarPorId(id));
            model.addAttribute("execucao", dto);
        } catch (Exception e) {
            log.error("Erro ao carregar execução {}: {}", id, e.getMessage(), e);
            model.addAttribute("erro", "Execução não encontrada.");
        }
        model.addAttribute("utilizador", u);
        return "execucoes/detalheexecucao";
    }
}
