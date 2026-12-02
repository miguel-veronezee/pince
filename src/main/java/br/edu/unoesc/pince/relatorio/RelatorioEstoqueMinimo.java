package br.edu.unoesc.pince.relatorio;

import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Component;

/**
 * Relatório de produtos cujo saldo atual está abaixo do estoque mínimo.
 *
 * <p>Especialização de {@link Relatorio}: consulta a view {@code vw_estoque_minimo} e a combina
 * com categoria e localização padrão do produto.
 */
@Component
public final class RelatorioEstoqueMinimo extends Relatorio {
  /** Define o código, o título e as colunas do relatório. */
  public RelatorioEstoqueMinimo() {
    super(
        "estoque-minimo",
        "Estoque abaixo do mínimo",
        List.of("Código", "Produto", "Categoria", "Localização padrão", "Saldo", "Mínimo"));
  }

  /**
   * {@inheritDoc}
   *
   * <p>Aceita apenas o filtro de produto; os demais campos do filtro são ignorados.
   */
  @Override
  public ConsultaRelatorio preparar(FiltroRelatorio filtro) {
    String sql =
        """
        SELECT p.id, p.nome, c.nome,
        concat(l.galpao, ' / ', l.corredor, ' / ', l.prateleira, ' / ', l.posicao), p.estoque_atual, p.estoque_minimo
        FROM public.vw_estoque_minimo v JOIN public.produto p ON p.id=v.id JOIN public.categoria c ON c.id=p.id_categoria
        JOIN public.localizacao l ON l.id=p.id_localizacao WHERE p.estoque_atual < p.estoque_minimo
        """;
    List<Object> args = new ArrayList<>();
    if (filtro.produto() != null) {
      sql += " AND p.id=?";
      args.add(filtro.produto());
    }
    return new ConsultaRelatorio(sql + " ORDER BY c.nome, p.nome, p.id", args);
  }
}
