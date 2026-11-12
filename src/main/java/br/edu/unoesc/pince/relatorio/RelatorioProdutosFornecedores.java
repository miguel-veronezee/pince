package br.edu.unoesc.pince.relatorio;

import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public final class RelatorioProdutosFornecedores extends Relatorio {
    public RelatorioProdutosFornecedores() {
        super("fornecimento", "Produtos e fornecedores", List.of("Código", "Produto", "Categoria", "Fornecedor", "Telefones", "Preço (R$)"));
    }
    @Override public ConsultaRelatorio preparar(FiltroRelatorio filtro) {
        String sql = """
                SELECT p.id,p.nome,c.nome,f.nome,
                (SELECT string_agg(t.numero, ', ' ORDER BY t.id) FROM public.telefone_fornecedor t WHERE t.id_fornecedor=f.id),
                pf.preco_unitario_aquisicao FROM public.produto p JOIN public.categoria c ON c.id=p.id_categoria
                JOIN public.produto_fornecedor pf ON pf.id_produto=p.id JOIN public.fornecedor f ON f.id=pf.id_fornecedor WHERE 1=1
                """;
        List<Object> args = new ArrayList<>();
        if (filtro.produto()!=null) { sql += " AND p.id=?"; args.add(filtro.produto()); }
        return new ConsultaRelatorio(sql + " ORDER BY c.nome,p.nome,p.id,f.id", args);
    }
}
