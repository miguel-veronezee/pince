package br.edu.unoesc.pince.web;

import br.edu.unoesc.pince.compra.CompraService;
import br.edu.unoesc.pince.estoque.EstoqueService;
import java.math.BigDecimal;
import java.util.UUID;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/pedidos")
public class CompraController {
  private final CompraService compras;
  private final EstoqueService estoque;

  public CompraController(CompraService compras, EstoqueService estoque) {
    this.compras = compras;
    this.estoque = estoque;
  }

  @GetMapping
  public String lista(@RequestParam(defaultValue = "1") long pagina, Model model) {
    model.addAttribute("pagina", compras.listar(pagina));
    model.addAttribute("produtos", compras.produtos());
    model.addAttribute("fornecedores", compras.fornecedores());
    return "compra/lista";
  }

  @PostMapping
  public String criar(
      @RequestParam int fornecedor,
      @RequestParam int produto,
      @RequestParam BigDecimal quantidade,
      @RequestParam BigDecimal preco) {
    return "redirect:/pedidos/" + compras.criar(fornecedor, produto, quantidade, preco);
  }

  @GetMapping("/{id}")
  public String detalhe(@PathVariable int id, Model model) {
    model.addAttribute("pedido", compras.detalhe(id));
    model.addAttribute("itens", compras.itens(id));
    model.addAttribute("auditoria", compras.auditoria(id));
    model.addAttribute("produtos", compras.produtos());
    model.addAttribute("lotes", estoque.lotes());
    model.addAttribute("setores", estoque.setores());
    model.addAttribute("chave", UUID.randomUUID());
    return "compra/detalhe";
  }

  @PostMapping("/{id}/itens")
  public String item(
      @PathVariable int id,
      @RequestParam(required = false) Integer item,
      @RequestParam int produto,
      @RequestParam BigDecimal quantidade,
      @RequestParam BigDecimal preco) {
    compras.salvarItem(id, item, produto, quantidade, preco);
    return "redirect:/pedidos/" + id;
  }

  @PostMapping("/{id}/itens/excluir")
  public String excluir(@PathVariable int id, @RequestParam int item) {
    compras.excluirItem(id, item);
    return "redirect:/pedidos/" + id;
  }

  @PostMapping("/{id}/status")
  public String status(@PathVariable int id, @RequestParam String acao) {
    compras.transicionar(id, acao);
    return "redirect:/pedidos/" + id;
  }

  @PostMapping("/{id}/receber")
  public String receber(
      @PathVariable int id,
      @RequestParam int item,
      @RequestParam int lote,
      @RequestParam int setor,
      @RequestParam BigDecimal quantidade,
      @RequestParam UUID chave,
      RedirectAttributes flash) {
    compras.receber(id, item, lote, setor, quantidade, chave);
    flash.addFlashAttribute(
        "mensagem", "Recebimento confirmado; estoque e status atualizados juntos.");
    return "redirect:/pedidos/" + id;
  }
}
