package com.tarefeiro.controller;

import com.tarefeiro.enums.EstadoExecucao;
import com.tarefeiro.model.Utilizador;
import com.tarefeiro.repository.EventoRepository;
import com.tarefeiro.repository.ExecucaoAcaoRepository;
import com.tarefeiro.repository.RegraAutomacaoRepository;
import com.tarefeiro.repository.UtilizadorRepository;
import com.tarefeiro.service.UtilizadorService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
@Slf4j
public class AdminController {

    private final UtilizadorRepository utilizadorRepository;
    private final UtilizadorService utilizadorService;
    private final RegraAutomacaoRepository regraRepository;
    private final EventoRepository eventoRepository;
    private final ExecucaoAcaoRepository execucaoRepository;

    @GetMapping
    public String painel(@AuthenticationPrincipal Utilizador u, Model model) {
        try {
            model.addAttribute("utilizador", u);
            model.addAttribute("totalUtilizadores", utilizadorRepository.count());
            model.addAttribute("utilizadoresAtivos", utilizadorRepository.findAllAtivos().size());
            model.addAttribute("totalRegras", regraRepository.count());
            model.addAttribute("totalEventos", eventoRepository.count());
            model.addAttribute("totalExecucoes", execucaoRepository.count());
            model.addAttribute("execucoesSucesso", execucaoRepository.countByEstado(EstadoExecucao.SUCESSO));
            model.addAttribute("execucoesFalha", execucaoRepository.countByEstado(EstadoExecucao.FALHA));
            // CORRIGIDO: usar query com JOIN FETCH para evitar LazyInitializationException
            model.addAttribute("execucoesRecentes",
                execucaoRepository.findTop20WithRegraOrderByIniciadoEmDesc(PageRequest.of(0, 20)));
            model.addAttribute("utilizadores", utilizadorRepository.findAll());
        } catch (Exception e) {
            log.error("Erro ao carregar painel admin: {}", e.getMessage(), e);
            model.addAttribute("erro", "Erro ao carregar dados do painel.");
        }
        return "admin/painel";
    }

    @GetMapping("/utilizadores")
    public String utilizadores(@AuthenticationPrincipal Utilizador u, Model model) {
        model.addAttribute("utilizador", u);
        model.addAttribute("utilizadores", utilizadorRepository.findAll());
        return "admin/utilizadores";
    }

    @PostMapping("/utilizadores/{id}/desativar")
    public String desativar(@PathVariable Long id, RedirectAttributes ra) {
        try {
            utilizadorService.desativar(id);
            ra.addFlashAttribute("sucesso", "Utilizador desativado.");
        } catch (Exception e) {
            ra.addFlashAttribute("erro", "Erro ao desativar utilizador.");
        }
        return "redirect:/admin/utilizadores";
    }

    @PostMapping("/utilizadores/{id}/ativar")
    public String ativar(@PathVariable Long id, RedirectAttributes ra) {
        try {
            utilizadorRepository.findById(id).ifPresent(user -> {
                user.setAtivo(true);
                utilizadorRepository.save(user);
            });
            ra.addFlashAttribute("sucesso", "Utilizador ativado.");
        } catch (Exception e) {
            ra.addFlashAttribute("erro", "Erro ao ativar utilizador.");
        }
        return "redirect:/admin/utilizadores";
    }
}
