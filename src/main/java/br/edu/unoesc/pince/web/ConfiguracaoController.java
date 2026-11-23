package br.edu.unoesc.pince.web;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import br.edu.unoesc.pince.configuracao.ConfiguracaoService;

/** Rotas de consulta e gravação das configurações autenticadas. */
@Controller
public class ConfiguracaoController {
    private final ConfiguracaoService configuracoes;

    public ConfiguracaoController(ConfiguracaoService configuracoes) {
        this.configuracoes = configuracoes;
    }

    @GetMapping("/configuracoes")
    public String pagina() {
        return "configuracoes";
    }

    @PostMapping("/configuracoes/preferencias")
    public String pessoais(@RequestParam String tema,
            @RequestParam String densidade, RedirectAttributes flash) {
        configuracoes.salvarPessoais(tema, densidade);
        flash.addFlashAttribute("mensagem", "Preferências salvas.");
        return "redirect:/configuracoes";
    }

    @PostMapping("/configuracoes/organizacao")
    public String organizacao(@RequestParam String nome, RedirectAttributes flash) {
        configuracoes.salvarOrganizacao(nome);
        flash.addFlashAttribute("mensagem", "Organização atualizada.");
        return "redirect:/configuracoes";
    }
}
