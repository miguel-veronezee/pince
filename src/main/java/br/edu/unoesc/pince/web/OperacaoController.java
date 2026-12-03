package br.edu.unoesc.pince.web;

import br.edu.unoesc.pince.cadastro.VinculoService;
import br.edu.unoesc.pince.dominio.Decimal;
import br.edu.unoesc.pince.estoque.EstoqueService;
import br.edu.unoesc.pince.seguranca.Acesso;
import java.time.LocalDate;
import java.util.UUID;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Rotas das operações de estoque: entrada e saída, histórico, disponibilidade, custos iniciais e
 * vínculos entre produtos e fornecedores.
 */
@Controller
public class OperacaoController {
  private final EstoqueService estoque;
  private final VinculoService vinculos;
  private final Acesso acesso;

  /**
   * @param estoque serviço de estoque
   * @param vinculos serviço de vínculos produto/fornecedor
   * @param acesso verificador de perfil
   */
  public OperacaoController(EstoqueService estoque, VinculoService vinculos, Acesso acesso) {
    this.estoque = estoque;
    this.vinculos = vinculos;
    this.acesso = acesso;
  }

  /**
   * Exibe o formulário de movimentação (exige perfil de operador).
   *
   * @param model modelo da página
   * @return nome do template
   */
  @GetMapping("/estoque")
  public String formulario(Model model) {
    acesso.exigir("OPERADOR");
    model.addAttribute("lotes", estoque.lotes());
    model.addAttribute("setores", estoque.setores());
    model.addAttribute("chave", UUID.randomUUID());
    return "estoque/movimentacao";
  }

  /**
   * Registra uma entrada ou saída.
   *
   * @param tipo {@code E} (entrada) ou {@code S} (saída)
   * @param lote lote movimentado
   * @param setor setor envolvido
   * @param quantidade quantidade movimentada
   * @param valor valor unitário (usado nas entradas)
   * @param chave chave de idempotência da operação
   * @param flash mensagem de confirmação
   * @return redirecionamento para o histórico do lote
   */
  @PostMapping("/estoque")
  public String movimentar(
      @RequestParam String tipo,
      @RequestParam Integer lote,
      @RequestParam Integer setor,
      @RequestParam Decimal quantidade,
      @RequestParam(required = false) Decimal valor,
      @RequestParam UUID chave,
      RedirectAttributes flash) {
    long id = estoque.movimentar(tipo, lote, setor, quantidade, valor, chave);
    flash.addFlashAttribute(
        "mensagem", ("S".equals(tipo) ? "Saída" : "Entrada") + " nº " + id + " registrada.");
    return "redirect:/historico?lote=" + lote;
  }

  /**
   * Exibe o histórico de movimentações com filtros e paginação.
   *
   * @param lote filtro de lote
   * @param produto filtro de produto
   * @param setor filtro de setor
   * @param tipo {@code E}, {@code S} ou vazio
   * @param inicio data inicial
   * @param fim data final
   * @param pagina página desejada
   * @param model modelo da página
   * @return nome do template
   */
  @GetMapping("/historico")
  public String historico(
      @RequestParam(required = false) Integer lote,
      @RequestParam(required = false) Integer produto,
      @RequestParam(required = false) Integer setor,
      @RequestParam(defaultValue = "") String tipo,
      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
          LocalDate inicio,
      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim,
      @RequestParam(defaultValue = "1") long pagina,
      Model model) {
    model.addAttribute(
        "pagina", estoque.consultar(lote, produto, setor, tipo, inicio, fim, pagina));
    model.addAttribute("lotes", estoque.lotes());
    model.addAttribute("produtos", estoque.produtos());
    model.addAttribute("setores", estoque.setores());
    model.addAttribute("lote", lote);
    model.addAttribute("produto", produto);
    model.addAttribute("setor", setor);
    model.addAttribute("tipo", tipo);
    model.addAttribute("inicio", inicio);
    model.addAttribute("fim", fim);
    return "estoque/historico";
  }

  /**
   * Lista os lotes que ainda precisam de custo inicial.
   *
   * @param model modelo da página
   * @return nome do template
   */
  @GetMapping("/custos-iniciais")
  public String custos(Model model) {
    model.addAttribute("lotes", estoque.custosPendentes());
    return "estoque/custos-iniciais";
  }

  /**
   * Define o custo inicial de um lote.
   *
   * @param lote lote que receberá o custo
   * @param custo custo unitário
   * @param flash mensagem de confirmação
   * @return redirecionamento para a lista de pendências
   */
  @PostMapping("/custos-iniciais")
  public String custo(
      @RequestParam Integer lote, @RequestParam Decimal custo, RedirectAttributes flash) {
    estoque.definirCusto(lote, custo);
    flash.addFlashAttribute("mensagem", "Custo inicial registrado.");
    return "redirect:/custos-iniciais";
  }

  /**
   * Lista os vínculos produto/fornecedor com totais-resumo.
   *
   * @param model modelo da página
   * @return nome do template
   */
  @GetMapping("/vinculos")
  public String vinculos(Model model) {
    var linhas = vinculos.listar();
    model.addAttribute("vinculos", linhas);
    model.addAttribute(
        "totalProdutosVinculados",
        linhas.stream().map(v -> v.get("id_produto")).distinct().count());
    model.addAttribute(
        "totalFornecedoresVinculados",
        linhas.stream().map(v -> v.get("id_fornecedor")).distinct().count());
    model.addAttribute(
        "totalProdutosAbaixoMinimo",
        linhas.stream()
            .filter(
                v ->
                    (Decimal.de(v.get("estoque_atual")))
                            .compareTo(Decimal.de(v.get("estoque_minimo")))
                        < 0)
            .map(v -> v.get("id_produto"))
            .distinct()
            .count());
    model.addAttribute("produtos", vinculos.produtos());
    model.addAttribute("fornecedores", vinculos.fornecedores());
    return "cadastro/vinculos";
  }

  /**
   * Cria ou atualiza um vínculo produto/fornecedor.
   *
   * @param produto produto vinculado
   * @param fornecedor fornecedor vinculado
   * @param preco preço unitário de aquisição
   * @param referencia código do produto no catálogo do fornecedor
   * @param flash mensagem de confirmação
   * @return redirecionamento para a lista de vínculos
   */
  @PostMapping("/vinculos")
  public String vincular(
      @RequestParam int produto,
      @RequestParam int fornecedor,
      @RequestParam Decimal preco,
      @RequestParam String referencia,
      RedirectAttributes flash) {
    vinculos.salvar(produto, fornecedor, preco, referencia);
    flash.addFlashAttribute("mensagem", "Vínculo salvo.");
    return "redirect:/vinculos";
  }

  /**
   * Consulta a disponibilidade de produtos e sua localização.
   *
   * @param busca nome ou código de barras
   * @param semEstoque restringe aos produtos sem saldo
   * @param pagina página desejada
   * @param model modelo da página
   * @return nome do template
   */
  @GetMapping("/disponibilidade")
  public String disponibilidade(
      @RequestParam(defaultValue = "") String busca,
      @RequestParam(defaultValue = "false") boolean semEstoque,
      @RequestParam(defaultValue = "1") long pagina,
      Model model) {
    model.addAttribute("pagina", estoque.disponibilidade(busca, semEstoque, pagina));
    model.addAttribute("busca", busca);
    model.addAttribute("semEstoque", semEstoque);
    return "estoque/disponibilidade";
  }
}
