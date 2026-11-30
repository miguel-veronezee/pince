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

@Controller
public class ConsultaController {
  private final ConsultaService service;

  public ConsultaController(ConsultaService service) {
    this.service = service;
  }

  public record Secao<T>(
      String id, String titulo, Pagina<T> pagina, String erro, String anterior, String proxima) {}

  @GetMapping("/")
  public String inicio() {
    return "inicio/index";
  }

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
