package br.edu.unoesc.pince;

import java.util.List;

/**
 * Resultado paginado. A primeira página é 1; uma consulta vazia tem uma página vazia.
 *
 * @param <T> tipo dos registros consultados
 * @param registros conteúdo da página
 * @param numero número da página, começando em um
 * @param tamanho quantidade máxima de registros por página
 * @param totalRegistros total encontrado antes da paginação
 */
public record Pagina<T>(List<T> registros, long numero, int tamanho, long totalRegistros) {
  /**
   * Copia os registros e verifica os metadados de navegação.
   *
   * @throws IllegalArgumentException se número ou tamanho forem menores que um, ou total negativo
   */
  public Pagina {
    registros = List.copyOf(registros);
    if (numero < 1 || tamanho < 1 || totalRegistros < 0) {
      throw new IllegalArgumentException("Metadados de paginação inválidos.");
    }
  }

  /**
   * @return quantidade de páginas; consultas vazias têm uma página
   */
  public long totalPaginas() {
    return Math.max(1, totalRegistros / tamanho + (totalRegistros % tamanho == 0 ? 0 : 1));
  }

  /**
   * @return verdadeiro se há uma página anterior
   */
  public boolean temAnterior() {
    return numero > 1;
  }

  /**
   * @return verdadeiro se há uma página posterior
   */
  public boolean temProxima() {
    return numero < totalPaginas();
  }
}
