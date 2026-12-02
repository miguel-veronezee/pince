package br.edu.unoesc.pince.relatorio;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Component;

/**
 * Relatório de consumo (saídas) agrupado por categoria e unidade de medida.
 *
 * <p>Especialização de {@link Relatorio}. O agrupamento por unidade evita somar quantidades
 * incompatíveis, como quilogramas e peças.
 */
@Component
public final class RelatorioConsumoCategoria extends Relatorio {
  /** Define o código, o título e as colunas do relatório. */
  public RelatorioConsumoCategoria() {
    super(
        "consumo",
        "Consumo por categoria e unidade",
        List.of(
            "Categoria",
            "Unidade",
            "Produtos com saída",
            "Movimentos",
            "Valor total (R$)",
            "Quantidade"));
  }

  /**
   * {@inheritDoc}
   *
   * <p>Aceita período, produto e setor. A data final é inclusiva: a consulta usa o início do dia
   * seguinte como limite exclusivo.
   */
  @Override
  public ConsultaRelatorio preparar(FiltroRelatorio filtro) {
    String sql =
        """
        SELECT c.nome,um.sigla,count(DISTINCT p.id),count(m.id),round(sum(m.quantidade*m.valor_unitario_movimentado),2),sum(m.quantidade)
        FROM public.categoria c JOIN public.produto p ON p.id_categoria=c.id
        JOIN public.unidade_medida um ON um.id=p.id_unidade_medida
        JOIN public.lote l ON l.id_produto=p.id JOIN public.vw_saidas m ON m.id_lote=l.id WHERE m.tipo='S'
        """;
    List<Object> args = new ArrayList<>();
    if (filtro.inicio() != null) {
      sql += " AND m.data_movimentacao>=?";
      args.add(Timestamp.valueOf(filtro.inicio().atStartOfDay()));
    }
    if (filtro.fim() != null) {
      sql += " AND m.data_movimentacao<?";
      args.add(Timestamp.valueOf(filtro.fim().plusDays(1).atStartOfDay()));
    }
    if (filtro.produto() != null) {
      sql += " AND p.id=?";
      args.add(filtro.produto());
    }
    if (filtro.setor() != null) {
      sql += " AND m.id_setor=?";
      args.add(filtro.setor());
    }
    return new ConsultaRelatorio(
        sql + " GROUP BY c.id,c.nome,um.id,um.sigla ORDER BY 5 DESC,c.id,um.id", args);
  }
}
