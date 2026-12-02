package br.edu.unoesc.pince.relatorio;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Component;

/**
 * Relatório das saídas de estoque em um período, com responsável e setor de destino.
 *
 * <p>Especialização de {@link Relatorio}, construída sobre a view {@code vw_saidas}.
 */
@Component
public final class RelatorioSaidasPeriodo extends Relatorio {
  /** Define o código, o título e as colunas do relatório. */
  public RelatorioSaidasPeriodo() {
    super(
        "saidas",
        "Saídas por período",
        List.of(
            "Movimento",
            "Produto",
            "Categoria",
            "Responsável",
            "Quantidade",
            "Data",
            "Setor",
            "Valor total (R$)"));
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
        SELECT m.id,p.nome,c.nome,u.nome,m.quantidade,to_char(m.data_movimentacao,'DD/MM/YYYY HH24:MI:SS'),s.nome,
        round(m.quantidade*m.valor_unitario_movimentado,2)
        FROM public.vw_saidas m JOIN public.lote l ON l.id=m.id_lote JOIN public.produto p ON p.id=l.id_produto
        JOIN public.categoria c ON c.id=p.id_categoria JOIN public.usuario u ON u.id=m.id_usuario
        JOIN public.setor s ON s.id=m.id_setor WHERE m.tipo='S'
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
    return new ConsultaRelatorio(sql + " ORDER BY m.data_movimentacao DESC,m.id DESC", args);
  }
}
