package br.edu.unoesc.pince.web;

import br.edu.unoesc.pince.cadastro.*;
import java.util.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/cadastros")
public class CadastroController {
  private final CadastroService service;

  public CadastroController(CadastroService service) {
    this.service = service;
  }

  @GetMapping
  public String menu(Model model) {
    model.addAttribute("tipos", service.permitidos());
    return "cadastro/index";
  }

  @GetMapping("/{nome}")
  public String lista(
      @PathVariable String nome, @RequestParam(defaultValue = "1") long pagina, Model model) {
    var tipo = TipoCadastro.porNome(nome);
    model.addAttribute("tipo", tipo);
    model.addAttribute("pagina", service.listar(tipo, pagina));
    model.addAttribute("nomes", service.nomesReferencias(tipo));
    return "cadastro/lista";
  }

  @GetMapping("/{nome}/formulario")
  public String formulario(
      @PathVariable String nome, @RequestParam(required = false) String id, Model model) {
    var tipo = TipoCadastro.porNome(nome);
    model.addAttribute("tipo", tipo);
    model.addAttribute("id", id);
    model.addAttribute("valores", id == null ? Map.of() : service.buscar(tipo, id));
    model.addAttribute("opcoes", service.opcoes(tipo));
    return "cadastro/formulario";
  }

  @PostMapping("/{nome}")
  public String salvar(
      @PathVariable String nome,
      @RequestParam(required = false) String id,
      @RequestParam Map<String, String> valores,
      RedirectAttributes flash) {
    service.salvar(TipoCadastro.porNome(nome), id, valores);
    flash.addFlashAttribute(
        "mensagem", id == null || id.isBlank() ? "Registro cadastrado." : "Alterações salvas.");
    return "redirect:/cadastros/" + nome;
  }

  @PostMapping("/{nome}/excluir")
  public String excluir(
      @PathVariable String nome, @RequestParam String id, RedirectAttributes flash) {
    service.excluir(TipoCadastro.porNome(nome), id);
    flash.addFlashAttribute("mensagem", "Registro excluído.");
    return "redirect:/cadastros/" + nome;
  }
}
