package br.edu.unoesc.pince.relatorio;

import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public final class RelatorioEstoqueMinimo extends Relatorio {
    public RelatorioEstoqueMinimo() {
        super("estoque-minimo", "Estoque abaixo do mínimo", List.of("Código", "Produto", "Categoria", "Localização padrão", "Saldo", "Mínimo"));
    }
    @Override public ConsultaRelatorio preparar(FiltroRelatorio filtro) {
        String sql = """
                SELECT p.id, p.nome, c.nome,
                concat(l.galpao, ' / ', l.corredor, ' / ', l.prateleira, ' / ', l.posicao), p.estoque_atual, p.estoque_minimo
                FROM public.vw_estoque_minimo v JOIN public.produto p ON p.id=v.id JOIN public.categoria c ON c.id=p.id_categoria
                JOIN public.localizacao l ON l.id=p.id_localizacao WHERE p.estoque_atual < p.estoque_minimo
                """;
        List<Object> args = new ArrayList<>();
        if (filtro.produto() != null) { sql += " AND p.id=?"; args.add(filtro.produto()); }
        return new ConsultaRelatorio(sql + " ORDER BY c.nome, p.nome, p.id", args);
    }
}
