package com.tarefeiro.controller;

import com.tarefeiro.dto.TarefaDTO;
import com.tarefeiro.model.Utilizador;
import com.tarefeiro.service.TarefaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/tarefas")
@RequiredArgsConstructor
public class TarefaController {

    private final TarefaService tarefaService;

    private static final List<String> CATEGORIAS = List.of(
        "SAUDE", "FINANCAS", "HABITACAO", "DOCUMENTOS", "TRABALHO", "GERAL"
    );

    private static final List<String> PRIORIDADES = List.of("ALTA", "MEDIA", "BAIXA");

    @GetMapping
    public String listar(@AuthenticationPrincipal Utilizador u,
                         @RequestParam(required = false) String categoria,
                         @RequestParam(required = false) String estado,
                         Model model) {
        var tarefas = (categoria != null && !categoria.isBlank())
            ? tarefaService.listarPorCategoria(u.getId(), categoria)
            : tarefaService.listarPorUtilizador(u.getId());

        model.addAttribute("tarefas", tarefas);
        model.addAttribute("categorias", CATEGORIAS);
        model.addAttribute("categoriaAtiva", categoria);
        model.addAttribute("utilizador", u);
        model.addAttribute("totalPendentes", tarefaService.contarPendentes(u.getId()));
        return "tarefas/listatarefas";
    }

    @GetMapping("/nova")
    public String novaForm(@AuthenticationPrincipal Utilizador u, Model model) {
        model.addAttribute("tarefaDTO", new TarefaDTO());
        model.addAttribute("categorias", CATEGORIAS);
        model.addAttribute("prioridades", PRIORIDADES);
        model.addAttribute("utilizador", u);
        return "tarefas/novatarefas";
    }

    @PostMapping("/nova")
    public String criar(@AuthenticationPrincipal Utilizador u,
                        @Valid @ModelAttribute TarefaDTO dto, BindingResult br,
                        Model model, RedirectAttributes ra) {
        if (br.hasErrors()) {
            model.addAttribute("categorias", CATEGORIAS);
            model.addAttribute("prioridades", PRIORIDADES);
            model.addAttribute("utilizador", u);
            return "tarefas/novatarefas";
        }
        tarefaService.criar(dto, u.getId());
        ra.addFlashAttribute("sucesso", "Tarefa criada com sucesso!");
        return "redirect:/tarefas";
    }

    @GetMapping("/{id}/editar")
    public String editarForm(@PathVariable Long id, @AuthenticationPrincipal Utilizador u, Model model) {
        var tarefa = tarefaService.buscarPorId(id);
        var dto = TarefaDTO.builder()
            .id(tarefa.getId()).titulo(tarefa.getTitulo()).descricao(tarefa.getDescricao())
            .categoria(tarefa.getCategoria()).prioridade(tarefa.getPrioridade())
            .estado(tarefa.getEstado()).prazo(tarefa.getPrazo()).notas(tarefa.getNotas())
            .build();
        model.addAttribute("tarefaDTO", dto);
        model.addAttribute("tarefaId", id);
        model.addAttribute("categorias", CATEGORIAS);
        model.addAttribute("prioridades", PRIORIDADES);
        model.addAttribute("utilizador", u);
        return "tarefas/editartarefa";
    }

    @PostMapping("/{id}/editar")
    public String editar(@PathVariable Long id, @AuthenticationPrincipal Utilizador u,
                         @Valid @ModelAttribute TarefaDTO dto, BindingResult br,
                         Model model, RedirectAttributes ra) {
        if (br.hasErrors()) {
            model.addAttribute("categorias", CATEGORIAS);
            model.addAttribute("prioridades", PRIORIDADES);
            model.addAttribute("utilizador", u);
            return "tarefas/editartarefa";
        }
        tarefaService.atualizar(id, dto, u.getId());
        ra.addFlashAttribute("sucesso", "Tarefa atualizada!");
        return "redirect:/tarefas";
    }

    @PostMapping("/{id}/concluir")
    public String concluir(@PathVariable Long id, @AuthenticationPrincipal Utilizador u, RedirectAttributes ra) {
        tarefaService.alternarEstado(id, u.getId());
        ra.addFlashAttribute("sucesso", "Estado da tarefa atualizado.");
        return "redirect:/tarefas";
    }

    @PostMapping("/{id}/excluir")
    public String excluir(@PathVariable Long id, @AuthenticationPrincipal Utilizador u, RedirectAttributes ra) {
        tarefaService.excluir(id, u.getId());
        ra.addFlashAttribute("sucesso", "Tarefa eliminada.");
        return "redirect:/tarefas";
    }
}
