package br.edu.unoesc.pince.web;

import br.edu.unoesc.pince.compra.CompraService;
import br.edu.unoesc.pince.estoque.EstoqueService;
import java.math.BigDecimal;
import java.util.UUID;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Rotas web dos pedidos de compra: criação, itens, confirmação, cancelamento e recebimento.
 *
 * <p>As regras e transições de estado ficam em {@link CompraService}.
 */
@Controller
@RequestMapping("/pedidos")
public class CompraController {
  private final CompraService compras;
  private final EstoqueService estoque;
  private final Formato fmt;

  /**
   * @param compras serviço de pedidos
   * @param estoque serviço de estoque, usado para listar lotes e setores
   * @param fmt formatador de números dos campos de formulário
   */
  public CompraController(CompraService compras, EstoqueService estoque, Formato fmt) {
    this.compras = compras;
    this.estoque = estoque;
    this.fmt = fmt;
  }

  /**
   * Lista os pedidos e prepara o formulário de novo pedido.
   *
   * @param pagina página desejada
   * @param model modelo da página
   * @return nome do template
   */
  @GetMapping
  public String lista(@RequestParam(defaultValue = "1") long pagina, Model model) {
    model.addAttribute("pagina", compras.listar(pagina));
    model.addAttribute("produtos", compras.produtos());
    model.addAttribute("fornecedores", compras.fornecedores());
    model.addAttribute(
        "vinculos",
        String.join(
            ",",
            compras.vinculos().stream()
                .map(v -> v.get("id_produto") + ":" + v.get("id_fornecedor") + ":" + v.get("preco"))
                .toList()));
    return "compra/lista";
  }

  /**
   * Cria um pedido com seu primeiro item.
   *
   * @param fornecedor fornecedor do pedido
   * @param produto produto do primeiro item
   * @param quantidade quantidade pedida
   * @param preco preço unitário
   * @param flash mensagem de confirmação
   * @return redirecionamento para o detalhe do pedido
   */
  @PostMapping
  public String criar(
      @RequestParam int fornecedor,
      @RequestParam int produto,
      @RequestParam BigDecimal quantidade,
      @RequestParam BigDecimal preco,
      RedirectAttributes flash) {
    int id = compras.criar(fornecedor, produto, quantidade, preco);
    flash.addFlashAttribute(
        "mensagem", "Pedido nº " + id + " criado. Adicione itens ou confirme o pedido.");
    return "redirect:/pedidos/" + id;
  }

  /**
   * Exibe o pedido com itens, total, auditoria e formulário de recebimento.
   *
   * @param id identificador do pedido
   * @param model modelo da página
   * @return nome do template
   */
  @GetMapping("/{id}")
  public String detalhe(@PathVariable int id, Model model) {
    var pedido = compras.detalhe(id);
    model.addAttribute("pedido", pedido);
    var itens = compras.itens(id);
    for (var i : itens) {
      var quantidade = (BigDecimal) i.get("quantidade");
      var pendente = quantidade.subtract((BigDecimal) i.get("quantidade_recebida"));
      i.put("quantidadeCampo", fmt.campo(quantidade));
      i.put("precoCampo", fmt.campo(i.get("preco_unitario")));
      i.put("pendente", pendente.signum() > 0);
      i.put("pendenteCampo", fmt.campo(pendente));
      i.put("pendenteTexto", fmt.quantidade(pendente));
    }
    model.addAttribute("itens", itens);
    model.addAttribute(
        "total",
        itens.stream()
            .map(i -> (BigDecimal) i.get("subtotal"))
            .reduce(BigDecimal.ZERO, BigDecimal::add));
    model.addAttribute("auditoria", compras.auditoria(id));
    var produtos = compras.produtosDoFornecedor((Integer) pedido.get("id_fornecedor"));
    produtos.forEach(p -> p.put("precoCampo", fmt.campo(p.get("preco"))));
    model.addAttribute("produtos", produtos);
    model.addAttribute("lotes", estoque.lotes());
    model.addAttribute("setores", estoque.setores());
    model.addAttribute("chave", UUID.randomUUID());
    return "compra/detalhe";
  }

  /**
   * Adiciona um item ou altera um item existente.
   *
   * @param id identificador do pedido
   * @param item item a alterar; ausente para adicionar
   * @param produto produto do item
   * @param quantidade quantidade pedida
   * @param preco preço unitário
   * @param flash mensagem de confirmação
   * @return redirecionamento para o detalhe do pedido
   */
  @PostMapping("/{id}/itens")
  public String item(
      @PathVariable int id,
      @RequestParam(required = false) Integer item,
      @RequestParam int produto,
      @RequestParam BigDecimal quantidade,
      @RequestParam BigDecimal preco,
      RedirectAttributes flash) {
    compras.salvarItem(id, item, produto, quantidade, preco);
    flash.addFlashAttribute("mensagem", item == null ? "Item adicionado." : "Item atualizado.");
    return "redirect:/pedidos/" + id;
  }

  /**
   * Remove um item do pedido.
   *
   * @param id identificador do pedido
   * @param item item removido
   * @param flash mensagem de confirmação
   * @return redirecionamento para o detalhe do pedido
   */
  @PostMapping("/{id}/itens/excluir")
  public String excluir(
      @PathVariable int id, @RequestParam int item, RedirectAttributes flash) {
    compras.excluirItem(id, item);
    flash.addFlashAttribute("mensagem", "Item removido do pedido.");
    return "redirect:/pedidos/" + id;
  }

  /**
   * Confirma ou cancela o pedido.
   *
   * @param id identificador do pedido
   * @param acao {@code confirmar} ou {@code cancelar}
   * @param flash mensagem de confirmação
   * @return redirecionamento para o detalhe do pedido
   */
  @PostMapping("/{id}/status")
  public String status(
      @PathVariable int id, @RequestParam String acao, RedirectAttributes flash) {
    compras.transicionar(id, acao);
    flash.addFlashAttribute(
        "mensagem",
        "cancelar".equals(acao)
            ? "Pedido cancelado."
            : "Pedido confirmado. Agora ele aguarda o recebimento.");
    return "redirect:/pedidos/" + id;
  }

  /**
   * Registra o recebimento, total ou parcial, de um item.
   *
   * @param id identificador do pedido
   * @param item item recebido
   * @param lote lote que recebe a quantidade
   * @param setor setor responsável pelo recebimento
   * @param quantidade quantidade recebida
   * @param chave chave de idempotência: reenvio do mesmo formulário não duplica o lançamento
   * @param flash mensagem de confirmação
   * @return redirecionamento para o detalhe do pedido
   */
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
        "mensagem", "Recebimento registrado. Estoque e situação do pedido atualizados.");
    return "redirect:/pedidos/" + id;
  }
}
