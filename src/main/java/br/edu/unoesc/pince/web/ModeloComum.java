package br.edu.unoesc.pince.web;

import br.edu.unoesc.pince.configuracao.ConfiguracaoService;
import br.edu.unoesc.pince.seguranca.Acesso;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/** Atributos compartilhados pelos templates HTML. */
@ControllerAdvice
public class ModeloComum {
  private final Acesso acesso;
  private final Environment ambiente;
  private final ConfiguracaoService configuracoes;

  /**
   * @param acesso dados do usuário autenticado
   * @param ambiente perfis ativos do Spring
   * @param configuracoes preferências e configuração da organização
   */
  public ModeloComum(Acesso acesso, Environment ambiente, ConfiguracaoService configuracoes) {
    this.acesso = acesso;
    this.ambiente = ambiente;
    this.configuracoes = configuracoes;
  }

  /**
   * @return {@code true} se há um usuário autenticado na requisição
   */
  private boolean autenticado() {
    var auth = SecurityContextHolder.getContext().getAuthentication();
    return auth != null && auth.isAuthenticated() && auth.getPrincipal() instanceof UserDetails;
  }

  /**
   * @return {@code true} se o perfil {@code demonstracao} está ativo
   */
  @ModelAttribute("modoDemonstracao")
  public boolean demonstracao() {
    return ambiente.acceptsProfiles(Profiles.of("demonstracao"));
  }

  /**
   * @return usuário autenticado, ou {@code null} nas páginas públicas
   */
  @ModelAttribute("usuarioAtual")
  public Acesso.UsuarioAtual usuario() {
    return autenticado() ? acesso.atual() : null;
  }

  /**
   * @return preferências do usuário, ou o padrão antes do login
   */
  @ModelAttribute("preferencias")
  public ConfiguracaoService.Preferencias preferencias() {
    return autenticado()
        ? configuracoes.pessoais()
        : new ConfiguracaoService.Preferencias("claro", "confortavel");
  }

  /**
   * @return nome da organização, ou {@code PINCE} antes do login
   */
  @ModelAttribute("nomeOrganizacao")
  public String organizacao() {
    return autenticado() ? configuracoes.organizacao() : "PINCE";
  }
}
