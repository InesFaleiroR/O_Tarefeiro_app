package com.tarefeiro.controller;

import com.tarefeiro.ai.InterpretadorIAService;
import com.tarefeiro.dto.IARequestDTO;
import com.tarefeiro.model.Utilizador;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/ia")
@RequiredArgsConstructor
@Slf4j
public class IAController {

    private final InterpretadorIAService iaService;

    @GetMapping
    public String pagina(@AuthenticationPrincipal Utilizador u, Model model) {
        model.addAttribute("iaRequest", new IARequestDTO());
        model.addAttribute("utilizador", u);
        return "ia/ia";
    }

    @PostMapping("/processar")
    public String processar(@AuthenticationPrincipal Utilizador u,
                            @Valid @ModelAttribute("iaRequest") IARequestDTO dto,
                            BindingResult br,
                            Model model) {
        model.addAttribute("utilizador", u);
        model.addAttribute("iaRequest", dto);

        if (br.hasErrors()) {
            log.warn("Validação IA falhou: {}", br.getAllErrors());
            return "ia/ia";
        }

        try {
            String tipo = dto.getTipo() != null ? dto.getTipo().trim().toUpperCase() : "RESUMIR";
            log.info("Processando pedido IA tipo={} para utilizador={}", tipo, u.getEmail());

            String resultado = switch (tipo) {
                case "RESUMIR", "RESUMIR_TEXTO", "RESUMIR_LINK" -> iaService.resumirTexto(dto.getTexto());
                case "CHECKLIST", "CRIAR_CHECKLIST"             -> iaService.criarChecklist(dto.getTexto());
                case "INTERPRETAR"                               -> iaService.interpretarIntencao(dto.getTexto());
                case "CRIAR_REGRA"                               -> iaService.sugerirRegraAutomacao(dto.getTexto());
                default                                          -> iaService.resumirTexto(dto.getTexto());
            };

            model.addAttribute("resultado", resultado);
        } catch (Exception e) {
            log.error("Erro ao processar pedido IA: {}", e.getMessage(), e);
            model.addAttribute("erro", "Ocorreu um erro ao processar o pedido. Tenta novamente.");
        }

        return "ia/ia";
    }
}
