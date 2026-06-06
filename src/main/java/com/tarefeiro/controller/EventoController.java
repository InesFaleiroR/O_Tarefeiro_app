package com.tarefeiro.controller;

import com.tarefeiro.dto.EventoDTO;
import com.tarefeiro.enums.TipoEvento;
import com.tarefeiro.model.Utilizador;
import com.tarefeiro.service.EventoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/eventos")
@RequiredArgsConstructor
@Slf4j
public class EventoController {

    private final EventoService eventoService;

    @GetMapping
    public String listar(@AuthenticationPrincipal Utilizador u,
                         @RequestParam(defaultValue = "0") int page,
                         Model model) {
        model.addAttribute("eventos", eventoService.listarPorUtilizador(u.getId(), PageRequest.of(page, 15)));
        model.addAttribute("page", page);
        model.addAttribute("utilizador", u);
        return "eventos/listaeventos";
    }

    @GetMapping("/novo")
    public String novoForm(@AuthenticationPrincipal Utilizador u, Model model) {
        model.addAttribute("eventoDTO", new EventoDTO());
        model.addAttribute("tiposEvento", TipoEvento.values());
        model.addAttribute("utilizador", u);
        return "eventos/novoevento";
    }

    @PostMapping("/novo")
    public String criar(@AuthenticationPrincipal Utilizador u,
                        @Valid @ModelAttribute("eventoDTO") EventoDTO dto,
                        BindingResult br,
                        Model model,
                        RedirectAttributes ra) {

        if (br.hasErrors()) {
            log.warn("Validação de evento falhou: {}", br.getAllErrors());
            model.addAttribute("tiposEvento", TipoEvento.values());
            model.addAttribute("utilizador", u);
            return "eventos/novoevento";
        }

        try {
            eventoService.criar(dto, u.getId());
            ra.addFlashAttribute("sucesso", "Evento criado com sucesso e em fila de processamento!");
            return "redirect:/eventos";
        } catch (Exception e) {
            log.error("Erro ao criar evento para utilizador {}: {}", u.getEmail(), e.getMessage(), e);
            model.addAttribute("erro", "Erro ao guardar o evento. Verifica os dados e tenta novamente.");
            model.addAttribute("tiposEvento", TipoEvento.values());
            model.addAttribute("utilizador", u);
            return "eventos/novoevento";
        }
    }

    @PostMapping("/{id}/excluir")
    public String excluir(@PathVariable Long id,
                          @AuthenticationPrincipal Utilizador u,
                          RedirectAttributes ra) {
        try {
            eventoService.excluir(id, u.getId());
            ra.addFlashAttribute("sucesso", "Evento eliminado com sucesso.");
        } catch (Exception e) {
            log.error("Erro ao eliminar evento {}: {}", id, e.getMessage());
            ra.addFlashAttribute("erro", "Não foi possível eliminar o evento.");
        }
        return "redirect:/eventos";
    }

    @GetMapping("/{id}")
    public String detalhe(@PathVariable Long id,
                          @AuthenticationPrincipal Utilizador u,
                          Model model) {
        try {
            model.addAttribute("evento", eventoService.buscarPorId(id));
        } catch (Exception e) {
            log.warn("Evento {} não encontrado para utilizador {}", id, u.getEmail());
            model.addAttribute("erro", "Evento não encontrado.");
        }
        model.addAttribute("utilizador", u);
        return "eventos/detalheevento";
    }
}
