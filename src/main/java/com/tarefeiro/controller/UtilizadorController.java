package com.tarefeiro.controller;

import com.tarefeiro.dto.UtilizadorDTO;
import com.tarefeiro.model.Utilizador;
import com.tarefeiro.service.UtilizadorService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/utilizadores")
@RequiredArgsConstructor
@Slf4j
public class UtilizadorController {

    private final UtilizadorService utilizadorService;

    @GetMapping("/registo")
    public String mostrarRegisto(Model model) {
        model.addAttribute("utilizadorDTO", new UtilizadorDTO());
        return "utilizadores/registo";
    }

    @PostMapping("/registo")
    public String registar(@Valid @ModelAttribute("utilizadorDTO") UtilizadorDTO dto,
                           BindingResult br, Model model, RedirectAttributes ra) {
        if (br.hasErrors()) {
            model.addAttribute("utilizadorDTO", dto);
            return "utilizadores/registo";
        }
        if (utilizadorService.emailExiste(dto.getEmail())) {
            model.addAttribute("erro", "Este email já está em uso.");
            model.addAttribute("utilizadorDTO", dto);
            return "utilizadores/registo";
        }
        utilizadorService.registar(dto);
        ra.addFlashAttribute("sucesso", "Conta criada com sucesso! Faz login.");
        return "redirect:/login";
    }

    // GET /perfil — passa o objeto com nome "dto" para coincidir com th:object="${dto}"
    @GetMapping("/perfil")
    public String perfil(@AuthenticationPrincipal Utilizador utilizador, Model model) {
        model.addAttribute("utilizador", utilizador);
        // CORRIGIDO: nome do atributo "dto" em vez de "utilizadorDTO"
        model.addAttribute("dto", UtilizadorDTO.builder()
                .nome(utilizador.getNome())
                .email(utilizador.getEmail())
                .build());
        return "utilizadores/perfil";
    }

    // POST /perfil — CORRIGIDO: mapeado para /perfil (não /perfil/atualizar)
    @PostMapping("/perfil")
    public String atualizarPerfil(@AuthenticationPrincipal Utilizador utilizador,
                                  @ModelAttribute("dto") UtilizadorDTO dto,
                                  BindingResult br,
                                  Model model, RedirectAttributes ra) {
        // Validação manual apenas do nome (email não é editável)
        if (dto.getNome() == null || dto.getNome().trim().length() < 2) {
            model.addAttribute("utilizador", utilizador);
            model.addAttribute("dto", dto);
            model.addAttribute("erro", "O nome deve ter pelo menos 2 caracteres.");
            return "utilizadores/perfil";
        }
        try {
            utilizadorService.atualizar(utilizador.getId(), dto);
            ra.addFlashAttribute("sucesso", "Perfil atualizado com sucesso!");
        } catch (Exception e) {
            log.error("Erro ao atualizar perfil do utilizador {}: {}", utilizador.getEmail(), e.getMessage(), e);
            ra.addFlashAttribute("erro", "Erro ao guardar o perfil. Tenta novamente.");
        }
        return "redirect:/utilizadores/perfil";
    }
}
