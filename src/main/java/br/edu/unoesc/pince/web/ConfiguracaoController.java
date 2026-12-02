package br.edu.unoesc.pince.web;

import br.edu.unoesc.pince.configuracao.ConfiguracaoService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Rotas de consulta e gravação das configurações autenticadas. */
@Controller
public class ConfiguracaoController {
  private final ConfiguracaoService configuracoes;

  /**
   * @param configuracoes serviço de preferências e configuração da organização
   */
  public ConfiguracaoController(ConfiguracaoService configuracoes) {
    this.configuracoes = configuracoes;
  }

  /**
   * @return template da página de configurações
   */
  @GetMapping("/configuracoes")
  public String pagina() {
    return "configuracao/index";
  }

  /**
   * Salva o tema e a densidade do usuário atual.
   *
   * @param tema tema visual
   * @param densidade densidade da interface
   * @param flash mensagem de confirmação
   * @return redirecionamento para a página de configurações
   */
  @PostMapping("/configuracoes/preferencias")
  public String pessoais(
      @RequestParam String tema, @RequestParam String densidade, RedirectAttributes flash) {
    configuracoes.salvarPessoais(tema, densidade);
    flash.addFlashAttribute("mensagem", "Preferências salvas.");
    return "redirect:/configuracoes";
  }

  /**
   * Altera o nome da organização exibido no sistema (somente administrador).
   *
   * @param nome novo nome
   * @param flash mensagem de confirmação
   * @return redirecionamento para a página de configurações
   */
  @PostMapping("/configuracoes/organizacao")
  public String organizacao(@RequestParam String nome, RedirectAttributes flash) {
    configuracoes.salvarOrganizacao(nome);
    flash.addFlashAttribute("mensagem", "Organização atualizada.");
    return "redirect:/configuracoes";
  }
}
