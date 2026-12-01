package br.edu.unoesc.pince.relatorio;

import br.edu.unoesc.pince.dominio.Validacao;
import java.time.LocalDate;

/**
 * Critérios compartilhados pelos relatórios. Campos nulos não restringem a consulta.
 *
 * @param inicio primeiro dia do período, quando aplicável
 * @param fim último dia incluído no período, quando aplicável
 * @param produto identificador opcional do produto
 * @param setor identificador opcional do setor
 */
public record FiltroRelatorio(LocalDate inicio, LocalDate fim, Integer produto, Integer setor) {
  /**
   * Valida as datas e os identificadores antes de preparar o SQL.
   *
   * @throws br.edu.unoesc.pince.dominio.RegraNegocioException se período ou IDs forem inválidos
   */
  public FiltroRelatorio {
    Validacao.periodo(inicio, fim);
    if (produto != null) Validacao.identificador(produto, "Produto");
    if (setor != null) Validacao.identificador(setor, "Setor");
  }
}
