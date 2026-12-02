package br.edu.unoesc.pince.consulta;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Projeções de leitura, sem representar entidades persistentes. */
public final class ResultadosConsulta {
  /** Classe utilitária: não deve ser instanciada. */
  private ResultadosConsulta() {}

  /**
   * Produto exibido nas consultas.
   *
   * @param id identificador
   * @param nome nome
   * @param categoria nome da categoria
   * @param saldo saldo atual
   * @param minimo estoque mínimo
   * @param unidade sigla da unidade de medida
   */
  public record Produto(
      Integer id,
      String nome,
      String categoria,
      BigDecimal saldo,
      BigDecimal minimo,
      String unidade) {
    /**
     * @return {@code true} se o saldo está abaixo do mínimo
     */
    public boolean estoqueBaixo() {
      return saldo.compareTo(minimo) < 0;
    }
  }

  /**
   * Fornecedor exibido nas consultas.
   *
   * @param id identificador
   * @param nome nome
   * @param cnpj CNPJ
   */
  public record Fornecedor(Integer id, String nome, String cnpj) {}

  /**
   * Movimentação exibida no histórico.
   *
   * @param id identificador
   * @param data data e hora do lançamento
   * @param produto nome do produto
   * @param tipo {@code E} (entrada) ou {@code S} (saída)
   * @param quantidade quantidade movimentada
   * @param valorUnitario valor unitário no momento da movimentação
   * @param setor nome do setor
   */
  public record Movimentacao(
      Integer id,
      LocalDateTime data,
      String produto,
      String tipo,
      BigDecimal quantidade,
      BigDecimal valorUnitario,
      String setor) {
    /**
     * @return {@code Entrada}, {@code Saída} ou o código original
     */
    public String descricaoTipo() {
      return "E".equals(tipo) ? "Entrada" : "S".equals(tipo) ? "Saída" : tipo;
    }
  }

  /**
   * Categoria exibida nas consultas.
   *
   * @param id identificador
   * @param nome nome
   * @param descricao descrição
   */
  public record Categoria(Integer id, String nome, String descricao) {}
}
