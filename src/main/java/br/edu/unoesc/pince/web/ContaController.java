package br.edu.unoesc.pince.web;

import br.edu.unoesc.pince.seguranca.UsuarioService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class ContaController {
  private final UsuarioService usuarios;

  public ContaController(UsuarioService usuarios) {
    this.usuarios = usuarios;
  }

  @GetMapping("/login")
  public String login() {
    return "conta/login";
  }

  @GetMapping("/senha")
  public String senha() {
    return "conta/senha";
  }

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

  @GetMapping("/usuarios")
  public String usuarios(Model model) {
    model.addAttribute("usuarios", usuarios.listar());
    return "administracao/usuarios";
  }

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
