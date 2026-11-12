package br.edu.unoesc.pince;

import java.util.List;

/** Resultado paginado. A primeira página é 1; uma consulta vazia tem uma página vazia. */
public record Pagina<T>(List<T> registros, long numero, int tamanho, long totalRegistros) {
    public Pagina {
        registros = List.copyOf(registros);
        if (numero < 1 || tamanho < 1 || totalRegistros < 0) {
            throw new IllegalArgumentException("Metadados de paginação inválidos.");
        }
    }
    public long totalPaginas() { return Math.max(1, totalRegistros / tamanho + (totalRegistros % tamanho == 0 ? 0 : 1)); }
    public boolean temAnterior() { return numero > 1; }
    public boolean temProxima() { return numero < totalPaginas(); }
}
