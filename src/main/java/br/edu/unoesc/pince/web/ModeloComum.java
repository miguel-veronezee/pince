package br.edu.unoesc.pince.web;

import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;
import br.edu.unoesc.pince.configuracao.ConfiguracaoService;
import br.edu.unoesc.pince.seguranca.Acesso;

/** Atributos compartilhados pelos templates HTML. */
@ControllerAdvice
public class ModeloComum {
    private final Acesso acesso;
    private final Environment ambiente;
    private final ConfiguracaoService configuracoes;

    public ModeloComum(Acesso acesso, Environment ambiente,
            ConfiguracaoService configuracoes) {
        this.acesso = acesso;
        this.ambiente = ambiente;
        this.configuracoes = configuracoes;
    }

    private boolean autenticado() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null && auth.isAuthenticated()
                && auth.getPrincipal() instanceof UserDetails;
    }

    @ModelAttribute("modoDemonstracao")
    public boolean demonstracao() {
        return ambiente.acceptsProfiles(Profiles.of("demonstracao"));
    }

    @ModelAttribute("usuarioAtual")
    public Acesso.UsuarioAtual usuario() {
        return autenticado() ? acesso.atual() : null;
    }

    @ModelAttribute("preferencias")
    public ConfiguracaoService.Preferencias preferencias() {
        return autenticado() ? configuracoes.pessoais()
                : new ConfiguracaoService.Preferencias("claro", "confortavel");
    }

    @ModelAttribute("nomeOrganizacao")
    public String organizacao() {
        return autenticado() ? configuracoes.organizacao() : "PINCE";
    }
}
