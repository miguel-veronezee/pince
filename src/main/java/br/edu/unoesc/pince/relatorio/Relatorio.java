package br.edu.unoesc.pince.relatorio;

import java.util.List;

/** Contrato polimórfico: cada relatório define sua consulta e suas colunas. */
public abstract class Relatorio {
  private final String codigo;
  private final String titulo;
  private final List<String> colunas;

  /**
   * Define a identificação e a ordem das colunas compartilhadas pela tela e pelo CSV.
   *
   * @param codigo identificador usado nas rotas e na seleção do relatório
   * @param titulo nome apresentado ao usuário
   * @param colunas cabeçalhos na ordem da consulta
   */
  protected Relatorio(String codigo, String titulo, List<String> colunas) {
    this.codigo = codigo;
    this.titulo = titulo;
    this.colunas = List.copyOf(colunas);
  }

  /**
   * @return identificador do tipo de relatório
   */
  public String getCodigo() {
    return codigo;
  }

  /**
   * @return título apresentado na interface
   */
  public String getTitulo() {
    return titulo;
  }

  /**
   * @return lista imutável dos cabeçalhos, na ordem dos valores retornados
   */
  public List<String> getColunas() {
    return colunas;
  }

  /**
   * Monta a consulta específica sem executá-la. O serviço aplica paginação ou limite de exportação.
   *
   * @param filtro critérios validados; cada relatório utiliza os campos aplicáveis
   * @return SQL parametrizado e valores na ordem dos marcadores
   */
  public abstract ConsultaRelatorio preparar(FiltroRelatorio filtro);

  /**
   * Separa o comando SQL dos valores fornecidos pelo usuário.
   *
   * @param sql consulta com marcadores JDBC, sem interpolação dos valores dos filtros
   * @param parametros valores na ordem dos marcadores
   */
  public record ConsultaRelatorio(String sql, List<Object> parametros) {
    /** Copia os parâmetros para impedir que o chamador altere a consulta já preparada. */
    public ConsultaRelatorio {
      parametros = List.copyOf(parametros);
    }
  }
}
