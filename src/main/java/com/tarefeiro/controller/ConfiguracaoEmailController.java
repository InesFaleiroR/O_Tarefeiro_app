package com.tarefeiro.controller;

import com.tarefeiro.dto.ConfiguracaoEmailDTO;
import com.tarefeiro.model.Utilizador;
import com.tarefeiro.service.ConfiguracaoEmailService;
import com.tarefeiro.service.EmailPollerService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/email")
@RequiredArgsConstructor
public class ConfiguracaoEmailController {

    private final ConfiguracaoEmailService emailService;
    private final EmailPollerService emailPollerService;

    @GetMapping("/configurar")
    public String configurar(@AuthenticationPrincipal Utilizador u, Model model) {
        model.addAttribute("utilizador", u);
        model.addAttribute("config", emailService.obterDTO(u.getId()));
        emailService.buscarPorUtilizador(u.getId()).ifPresent(c -> {
            model.addAttribute("configAtiva", c.getAtiva());
            model.addAttribute("ultimoScan", c.getUltimoScan());
            model.addAttribute("emailsProcessados", c.getEmailsProcessados());
        });
        return "email/configurar";
    }

    @PostMapping("/configurar")
    public String guardar(@AuthenticationPrincipal Utilizador u,
                          @ModelAttribute ConfiguracaoEmailDTO dto,
                          RedirectAttributes ra) {
        try {
            emailService.guardar(dto, u.getId());
            ra.addFlashAttribute("sucesso", "Configuração de email guardada com sucesso!");
        } catch (Exception e) {
            ra.addFlashAttribute("erro", "Erro ao guardar: " + e.getMessage());
        }
        return "redirect:/email/configurar";
    }

    @PostMapping("/ativar")
    public String ativar(@AuthenticationPrincipal Utilizador u,
                         @RequestParam boolean ativa,
                         RedirectAttributes ra) {
        emailService.ativar(u.getId(), ativa);
        ra.addFlashAttribute("sucesso", ativa
            ? "Monitorização de email ativada! O Tarefeiro vai verificar a caixa de entrada automaticamente."
            : "Monitorização de email desativada.");
        return "redirect:/email/configurar";
    }

    @PostMapping("/testar")
    public String testar(@AuthenticationPrincipal Utilizador u, RedirectAttributes ra) {
        boolean ok = emailService.testarLigacao(u.getId());
        if (ok) {
            ra.addFlashAttribute("sucesso",
                "✅ Ligação testada com sucesso! O servidor IMAP responde corretamente.");
        } else {
            ra.addFlashAttribute("erro",
                "❌ Não foi possível ligar ao servidor. Verifica o host, porta e credenciais. " +
                "Para Gmail, usa uma palavra-passe de aplicação (não a senha normal).");
        }
        return "redirect:/email/configurar";
    }

    /**
     * Endpoint de scan manual: permite ao utilizador forçar uma verificação
     * imediata da caixa de entrada sem esperar pelo próximo ciclo automático.
     */
    @PostMapping("/scan")
    public String scanManual(@AuthenticationPrincipal Utilizador u, RedirectAttributes ra) {
        try {
            int processados = emailPollerService.verificarUtilizador(u.getId());
            if (processados > 0) {
                ra.addFlashAttribute("sucesso",
                    "✅ Scan concluído! " + processados + " email(s) processado(s) e convertido(s) em eventos.");
            } else {
                ra.addFlashAttribute("sucesso",
                    "✅ Scan concluído! Não foram encontrados emails não lidos na caixa de entrada.");
            }
        } catch (Exception e) {
            ra.addFlashAttribute("erro",
                "❌ Erro durante o scan: " + e.getMessage() +
                ". Verifica se a configuração IMAP está correta e a conta está ativa.");
        }
        return "redirect:/email/configurar";
    }
}
