package br.edu.unoesc.pince.consulta;

import br.edu.unoesc.pince.Pagina;
import br.edu.unoesc.pince.consulta.ResultadosConsulta.*;
import br.edu.unoesc.pince.dominio.Decimal;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.sql.DataSource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

/**
 * Leitura paginada das consultas da tela inicial.
 *
 * <p>As consultas executam em transação somente leitura com isolamento {@code REPEATABLE_READ}, de
 * modo que a contagem total e a página lida enxerguem os mesmos dados. Os valores informados pelo
 * usuário são sempre enviados como parâmetros JDBC.
 */
@Repository
@Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
public class ConsultaRepository {
  private final JdbcTemplate jdbc;

  /**
   * @param dataSource fonte de dados; as consultas têm limite de 5 segundos
   */
  public ConsultaRepository(DataSource dataSource) {
    jdbc = new JdbcTemplate(dataSource);
    jdbc.setQueryTimeout(5);
  }

  /**
   * @return nome do banco atual
   */
  public String nomeBanco() {
    return jdbc.queryForObject("SELECT current_database()", String.class);
  }

  /**
   * Busca produtos por nome ou código de barras.
   *
   * @param busca termo já normalizado
   * @param estoqueBaixo restringe aos produtos abaixo do mínimo
   * @param numero página desejada (ajustada ao intervalo existente)
   * @param tamanho registros por página (1 a 100)
   * @return página de produtos
   */
  public Pagina<Produto> produtos(String busca, boolean estoqueBaixo, long numero, int tamanho) {
    String from =
        """
        FROM public.produto p
        LEFT JOIN public.categoria c ON c.id = p.id_categoria
        LEFT JOIN public.unidade_medida u ON u.id = p.id_unidade_medida
        WHERE (p.nome ILIKE ? ESCAPE '!' OR p.codigo_barras ILIKE ? ESCAPE '!')
        """;
    if (estoqueBaixo) from += " AND p.estoque_atual < p.estoque_minimo";
    return paginar(
        "p.id, p.nome, c.nome AS categoria, p.estoque_atual, p.estoque_minimo, u.sigla",
        from,
        "p.id",
        List.of(termo(busca), termo(busca)),
        numero,
        tamanho,
        (rs, n) ->
            new Produto(
                rs.getInt("id"),
                rs.getString("nome"),
                rs.getString("categoria"),
                Decimal.de(rs.getString("estoque_atual")),
                Decimal.de(rs.getString("estoque_minimo")),
                rs.getString("sigla")));
  }

  /**
   * Busca fornecedores por nome ou CNPJ.
   *
   * @param busca termo já normalizado
   * @param numero página desejada
   * @param tamanho registros por página (1 a 100)
   * @return página de fornecedores
   */
  public Pagina<Fornecedor> fornecedores(String busca, long numero, int tamanho) {
    return paginar(
        "id, nome, cnpj",
        "FROM public.fornecedor WHERE nome ILIKE ? ESCAPE '!' OR cnpj ILIKE ? ESCAPE '!'",
        "id",
        List.of(termo(busca), termo(busca)),
        numero,
        tamanho,
        (rs, n) -> new Fornecedor(rs.getInt("id"), rs.getString("nome"), rs.getString("cnpj")));
  }

  /**
   * Lista movimentações, da mais recente para a mais antiga.
   *
   * @param tipo {@code E}, {@code S} ou vazio para todas
   * @param inicio data inicial inclusiva, ou {@code null}
   * @param fim data final inclusiva, ou {@code null}
   * @param numero página desejada
   * @param tamanho registros por página (1 a 100)
   * @return página de movimentações
   */
  public Pagina<Movimentacao> movimentacoes(
      String tipo, LocalDate inicio, LocalDate fim, long numero, int tamanho) {
    String from =
        """
        FROM public.movimentacao m
        LEFT JOIN public.lote l ON l.id = m.id_lote
        LEFT JOIN public.produto p ON p.id = l.id_produto
        LEFT JOIN public.setor s ON s.id = m.id_setor WHERE 1 = 1
        """;
    List<Object> parametros = new ArrayList<>();
    if (!tipo.isEmpty()) {
      from += " AND m.tipo = ?";
      parametros.add(tipo);
    }
    if (inicio != null) {
      from += " AND m.data_movimentacao >= ?";
      parametros.add(Timestamp.valueOf(inicio.atStartOfDay()));
    }
    if (fim != null) {
      from += " AND m.data_movimentacao < ?";
      parametros.add(Timestamp.valueOf(fim.plusDays(1).atStartOfDay()));
    }
    return paginar(
        "m.id, m.data_movimentacao, p.nome AS produto, m.tipo, m.quantidade,"
            + " m.valor_unitario_movimentado, s.nome AS setor",
        from,
        "m.data_movimentacao DESC, m.id DESC",
        parametros,
        numero,
        tamanho,
        (rs, n) ->
            new Movimentacao(
                rs.getInt("id"),
                rs.getTimestamp("data_movimentacao").toLocalDateTime(),
                rs.getString("produto"),
                rs.getString("tipo"),
                Decimal.de(rs.getString("quantidade")),
                Decimal.de(rs.getString("valor_unitario_movimentado")),
                rs.getString("setor")));
  }

  /**
   * @param numero página desejada
   * @param tamanho registros por página (1 a 100)
   * @return página de categorias
   */
  public Pagina<Categoria> categorias(long numero, int tamanho) {
    return paginar(
        "id, nome, descricao",
        "FROM public.categoria",
        "id",
        List.of(),
        numero,
        tamanho,
        (rs, n) -> new Categoria(rs.getInt("id"), rs.getString("nome"), rs.getString("descricao")));
  }

  // COUNT e SELECT compartilham exatamente o mesmo FROM, filtros e parâmetros.
  // A transação de leitura mantém as duas consultas na mesma visão dos dados.
  private <T> Pagina<T> paginar(
      String campos,
      String from,
      String ordem,
      List<?> parametros,
      long solicitada,
      int tamanho,
      RowMapper<T> mapper) {
    if (tamanho < 1 || tamanho > 100)
      throw new br.edu.unoesc.pince.dominio.RegraNegocioException(
          "Tamanho da página deve estar entre 1 e 100.");
    long total = jdbc.queryForObject("SELECT COUNT(*) " + from, Long.class, parametros.toArray());
    long ultima = Math.max(1, total / tamanho + (total % tamanho == 0 ? 0 : 1));
    long atual = Math.min(Math.max(1, solicitada), ultima);
    List<Object> argumentos = new ArrayList<>(parametros);
    argumentos.add(tamanho);
    argumentos.add((atual - 1) * tamanho);
    List<T> registros =
        jdbc.query(
            "SELECT " + campos + " " + from + " ORDER BY " + ordem + " LIMIT ? OFFSET ?",
            mapper,
            argumentos.toArray());
    return new Pagina<>(registros, atual, tamanho, total);
  }

  /**
   * Prepara o termo para {@code ILIKE}, escapando {@code %}, {@code _} e o próprio caractere de
   * escape.
   */
  private String termo(String texto) {
    return "%" + texto.replace("!", "!!").replace("%", "!%").replace("_", "!_") + "%";
  }
}
