package br.edu.unoesc.pince.web;

import br.edu.unoesc.pince.seguranca.UsuarioService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Rotas da conta do usuário: login, troca de senha e administração de usuários. */
@Controller
public class ContaController {
  private final UsuarioService usuarios;

  /**
   * @param usuarios serviço de contas
   */
  public ContaController(UsuarioService usuarios) {
    this.usuarios = usuarios;
  }

  /**
   * @return template da tela de login
   */
  @GetMapping("/login")
  public String login() {
    return "conta/login";
  }

  /**
   * @return template do formulário de troca de senha
   */
  @GetMapping("/senha")
  public String senha() {
    return "conta/senha";
  }

  /**
   * Troca a senha e encerra a sessão, obrigando um novo login.
   *
   * @param atual senha vigente
   * @param nova nova senha
   * @param confirmar repetição da nova senha
   * @param request requisição atual
   * @param response resposta atual
   * @return redirecionamento para o login
   */
  @PostMapping("/senha")
  public String senha(
      @RequestParam String atual,
      @RequestParam String nova,
      @RequestParam String confirmar,
      jakarta.servlet.http.HttpServletRequest request,
      jakarta.servlet.http.HttpServletResponse response) {
    usuarios.trocarSenha(atual, nova, confirmar);
    var autenticacao =
        org.springframework.security.core.context.SecurityContextHolder.getContext()
            .getAuthentication();
    new org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler()
        .logout(request, response, autenticacao);
    return "redirect:/login?alterada";
  }

  /**
   * Lista as contas (somente administrador).
   *
   * @param model modelo da página
   * @return nome do template
   */
  @GetMapping("/usuarios")
  public String usuarios(Model model) {
    model.addAttribute("usuarios", usuarios.listar());
    return "administracao/usuarios";
  }

  /**
   * Cria ou altera uma conta (somente administrador).
   *
   * @param id conta alterada; ausente para criar
   * @param nome nome completo
   * @param login identificador de acesso
   * @param perfil perfil de acesso
   * @param ativo se a conta está ativa
   * @param senha senha nova; vazia mantém a atual na edição
   * @param flash mensagem de confirmação
   * @return redirecionamento para a lista
   */
  @PostMapping("/usuarios")
  public String salvar(
      @RequestParam(required = false) Integer id,
      @RequestParam String nome,
      @RequestParam String login,
      @RequestParam String perfil,
      @RequestParam(defaultValue = "false") boolean ativo,
      @RequestParam(defaultValue = "") String senha,
      RedirectAttributes flash) {
    usuarios.salvar(id, nome, login, perfil, ativo, senha);
    flash.addFlashAttribute("mensagem", "Usuário salvo.");
    return "redirect:/usuarios";
  }
}
