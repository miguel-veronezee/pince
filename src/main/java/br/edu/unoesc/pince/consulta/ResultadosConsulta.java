package br.edu.unoesc.pince.consulta;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Projeções de leitura, sem representar entidades persistentes. */
public final class ResultadosConsulta {
  private ResultadosConsulta() {}

  public record Produto(
      Integer id,
      String nome,
      String categoria,
      BigDecimal saldo,
      BigDecimal minimo,
      String unidade) {
    public boolean estoqueBaixo() {
      return saldo.compareTo(minimo) < 0;
    }
  }

  public record Fornecedor(Integer id, String nome, String cnpj) {}

  public record Movimentacao(
      Integer id,
      LocalDateTime data,
      String produto,
      String tipo,
      BigDecimal quantidade,
      BigDecimal valorUnitario,
      String setor) {
    public String descricaoTipo() {
      return "E".equals(tipo) ? "Entrada" : "S".equals(tipo) ? "Saída" : tipo;
    }
  }

  public record Categoria(Integer id, String nome, String descricao) {}
}
