package br.edu.unoesc.pince.relatorio;

import java.time.LocalDate;
import br.edu.unoesc.pince.dominio.Validacao;

public record FiltroRelatorio(LocalDate inicio, LocalDate fim, Integer produto, Integer setor) {
    public FiltroRelatorio {
        Validacao.periodo(inicio, fim);
        if (produto != null) Validacao.identificador(produto, "Produto");
        if (setor != null) Validacao.identificador(setor, "Setor");
    }
}
