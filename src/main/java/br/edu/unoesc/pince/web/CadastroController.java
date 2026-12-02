package br.edu.unoesc.pince.web;

import br.edu.unoesc.pince.cadastro.*;
import java.util.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Rotas web dos cadastros de apoio (categorias, unidades, localizações, setores, produtos,
 * fornecedores, lotes e demais tipos descritos em {@link TipoCadastro}).
 *
 * <p>As regras e permissões ficam em {@link CadastroService}; o controlador apenas prepara o
 * modelo e redireciona.
 */
@Controller
@RequestMapping("/cadastros")
public class CadastroController {
  private final CadastroService service;

  /**
   * @param service serviço de cadastros
   */
  public CadastroController(CadastroService service) {
    this.service = service;
  }

  /**
   * Exibe o menu com os cadastros que o perfil do usuário pode acessar.
   *
   * @param model modelo da página
   * @return nome do template
   */
  @GetMapping
  public String menu(Model model) {
    model.addAttribute("tipos", service.permitidos());
    return "cadastro/index";
  }

  /**
   * Lista os registros de um cadastro.
   *
   * @param nome nome do cadastro na rota
   * @param pagina página desejada
   * @param model modelo da página
   * @return nome do template
   */
  @GetMapping("/{nome}")
  public String lista(
      @PathVariable String nome, @RequestParam(defaultValue = "1") long pagina, Model model) {
    var tipo = TipoCadastro.porNome(nome);
    model.addAttribute("tipo", tipo);
    model.addAttribute("pagina", service.listar(tipo, pagina));
    model.addAttribute("nomes", service.nomesReferencias(tipo));
    return "cadastro/lista";
  }

  /**
   * Exibe o formulário de inclusão ou edição.
   *
   * @param nome nome do cadastro
   * @param id chave do registro; ausente para inclusão
   * @param model modelo da página
   * @return nome do template
   */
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

  /**
   * Grava um registro novo ou alterado e volta à lista.
   *
   * @param nome nome do cadastro
   * @param id chave do registro; ausente para inclusão
   * @param valores campos do formulário
   * @param flash mensagem exibida após o redirecionamento
   * @return redirecionamento para a lista
   */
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

  /**
   * Exclui um registro e volta à lista.
   *
   * @param nome nome do cadastro
   * @param id chave do registro
   * @param flash mensagem exibida após o redirecionamento
   * @return redirecionamento para a lista
   */
  @PostMapping("/{nome}/excluir")
  public String excluir(
      @PathVariable String nome, @RequestParam String id, RedirectAttributes flash) {
    service.excluir(TipoCadastro.porNome(nome), id);
    flash.addFlashAttribute("mensagem", "Registro excluído.");
    return "redirect:/cadastros/" + nome;
  }
}
