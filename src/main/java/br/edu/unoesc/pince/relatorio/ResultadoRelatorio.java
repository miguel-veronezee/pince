package br.edu.unoesc.pince.relatorio;

import java.util.List;

/**
 * Resultado de apresentação imutável, sem referências ao banco ou a serviços.
 *
 * @param titulo nome do relatório
 * @param colunas cabeçalhos na ordem dos valores
 * @param linhas células de cada registro, já convertidas para texto
 */
public record ResultadoRelatorio(String titulo, List<String> colunas, List<List<String>> linhas) {
  /** Copia cabeçalhos e linhas para que a apresentação não altere o resultado consultado. */
  public ResultadoRelatorio {
    colunas = List.copyOf(colunas);
    linhas = linhas.stream().map(List::copyOf).toList();
  }
}
