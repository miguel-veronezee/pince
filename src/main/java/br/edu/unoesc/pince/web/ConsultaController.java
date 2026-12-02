package br.edu.unoesc.pince.web;

import br.edu.unoesc.pince.Pagina;
import br.edu.unoesc.pince.consulta.ConsultaService;
import java.util.List;
import java.util.function.Supplier;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.util.UriComponentsBuilder;

/**
 * Rotas da página inicial e da tela de consultas (produtos, fornecedores, movimentações e
 * categorias).
 */
@Controller
public class ConsultaController {
  private final ConsultaService service;

  /**
   * @param service serviço de consultas
   */
  public ConsultaController(ConsultaService service) {
    this.service = service;
  }

  /**
   * Seção da tela de consultas.
   *
   * @param <T> tipo dos registros
   * @param id identificador da seção na página
   * @param titulo título exibido
   * @param pagina registros da página atual
   * @param erro mensagem de erro da seção, se houver
   * @param anterior ligação para a página anterior
   * @param proxima ligação para a próxima página
   */
  public record Secao<T>(
      String id, String titulo, Pagina<T> pagina, String erro, String anterior, String proxima) {}

  /**
   * @return template da página inicial
   */
  @GetMapping("/")
  public String inicio() {
    return "inicio/index";
  }

  /**
   * Executa as quatro consultas da tela, mantendo os filtros e a paginação de cada seção.
   *
   * <p>Se o banco estiver indisponível, a página é exibida com uma mensagem de conexão.
   *
   * @param produto busca de produtos
   * @param estoqueBaixo restringe aos produtos abaixo do mínimo
   * @param fornecedor busca de fornecedores
   * @param tipo tipo de movimentação
   * @param inicio data inicial das movimentações
   * @param fim data final das movimentações
   * @param paginaProdutos página de produtos
   * @param paginaFornecedores página de fornecedores
   * @param paginaMovimentacoes página de movimentações
   * @param paginaCategorias página de categorias
   * @param model modelo da página
   * @return nome do template
   */
  @GetMapping("/consultas")
  public String index(
      @RequestParam(defaultValue = "") String produto,
      @RequestParam(defaultValue = "false") boolean estoqueBaixo,
      @RequestParam(defaultValue = "") String fornecedor,
      @RequestParam(defaultValue = "") String tipo,
      @RequestParam(defaultValue = "") String inicio,
      @RequestParam(defaultValue = "") String fim,
      @RequestParam(defaultValue = "1") long paginaProdutos,
      @RequestParam(defaultValue = "1") long paginaFornecedores,
      @RequestParam(defaultValue = "1") long paginaMovimentacoes,
      @RequestParam(defaultValue = "1") long paginaCategorias,
      Model model) {
    model.addAttribute("produto", produto);
    model.addAttribute("estoqueBaixo", estoqueBaixo);
    model.addAttribute("fornecedor", fornecedor);
    model.addAttribute("tipo", tipo);
    model.addAttribute("inicio", inicio);
    model.addAttribute("fim", fim);
    model.addAttribute("conectado", false);
    try {
      model.addAttribute("banco", service.nomeBanco());
      model.addAttribute("conectado", true);
    } catch (DataAccessException exception) {
      model.addAttribute(
          "erroConexao",
          "Não foi possível conectar. Confira o PostgreSQL, o banco e a configuração da conexão.");
      return "consulta/index";
    }
    UriComponentsBuilder links =
        UriComponentsBuilder.fromPath("/consultas")
            .queryParam("produto", produto)
            .queryParam("estoqueBaixo", estoqueBaixo)
            .queryParam("fornecedor", fornecedor)
            .queryParam("tipo", tipo)
            .queryParam("inicio", inicio)
            .queryParam("fim", fim)
            .queryParam("paginaProdutos", Math.max(1, paginaProdutos))
            .queryParam("paginaFornecedores", Math.max(1, paginaFornecedores))
            .queryParam("paginaMovimentacoes", Math.max(1, paginaMovimentacoes))
            .queryParam("paginaCategorias", Math.max(1, paginaCategorias));
    model.addAttribute(
        "secoes",
        List.of(
            secao(
                "produtos",
                "Produtos",
                "paginaProdutos",
                links,
                () -> service.consultarProdutos(produto, estoqueBaixo, paginaProdutos)),
            secao(
                "fornecedores",
                "Fornecedores",
                "paginaFornecedores",
                links,
                () -> service.consultarFornecedores(fornecedor, paginaFornecedores)),
            secao(
                "movimentacoes",
                "Movimentações",
                "paginaMovimentacoes",
                links,
                () -> service.consultarMovimentacoes(tipo, inicio, fim, paginaMovimentacoes)),
            secao(
                "categorias",
                "Categorias",
                "paginaCategorias",
                links,
                () -> service.consultarCategorias(paginaCategorias))));
    return "consulta/index";
  }

  private <T> Secao<T> secao(
      String id,
      String titulo,
      String parametro,
      UriComponentsBuilder links,
      Supplier<Pagina<T>> consulta) {
    try {
      Pagina<T> pagina = consulta.get();
      return new Secao<>(
          id,
          titulo,
          pagina,
          null,
          pagina.temAnterior() ? link(links, parametro, pagina.numero() - 1, id) : null,
          pagina.temProxima() ? link(links, parametro, pagina.numero() + 1, id) : null);
    } catch (IllegalArgumentException exception) {
      return new Secao<>(id, titulo, null, exception.getMessage(), null, null);
    } catch (DataAccessException exception) {
      return new Secao<>(
          id,
          titulo,
          null,
          "Não foi possível consultar esta seção. Confira as tabelas, colunas e permissões de"
              + " leitura.",
          null,
          null);
    }
  }

  private String link(UriComponentsBuilder base, String parametro, long pagina, String ancora) {
    return base.cloneBuilder()
        .replaceQueryParam(parametro, pagina)
        .fragment(ancora)
        .build()
        .encode()
        .toUriString();
  }
}
