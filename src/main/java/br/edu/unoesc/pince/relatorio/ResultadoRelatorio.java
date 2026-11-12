package br.edu.unoesc.pince.relatorio;

import java.util.List;

/** Resultado de apresentação imutável, sem referências ao banco ou a serviços. */
public record ResultadoRelatorio(String titulo, List<String> colunas, List<List<String>> linhas) {
    public ResultadoRelatorio {
        colunas = List.copyOf(colunas);
        linhas = linhas.stream().map(List::copyOf).toList();
    }
}
