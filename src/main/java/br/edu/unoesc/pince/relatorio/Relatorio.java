package br.edu.unoesc.pince.relatorio;

import java.util.List;

/** Contrato polimórfico: cada relatório define sua consulta e suas colunas. */
public abstract class Relatorio {
  private final String codigo;
  private final String titulo;
  private final List<String> colunas;

  protected Relatorio(String codigo, String titulo, List<String> colunas) {
    this.codigo = codigo;
    this.titulo = titulo;
    this.colunas = List.copyOf(colunas);
  }

  public String getCodigo() {
    return codigo;
  }

  public String getTitulo() {
    return titulo;
  }

  public List<String> getColunas() {
    return colunas;
  }

  public abstract ConsultaRelatorio preparar(FiltroRelatorio filtro);

  public record ConsultaRelatorio(String sql, List<Object> parametros) {
    public ConsultaRelatorio {
      parametros = List.copyOf(parametros);
    }
  }
}
