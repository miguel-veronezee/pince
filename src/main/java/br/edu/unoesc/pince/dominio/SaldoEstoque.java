package br.edu.unoesc.pince.dominio;

/** Encapsula o saldo: não existe setter que permita contornar entrada e saída. */
public final class SaldoEstoque {
  private Decimal quantidade;

  /**
   * Reconstrói um saldo existente, inclusive quando está zerado.
   *
   * @param quantidade saldo não negativo, compatível com numeric(14,3)
   * @throws RegraNegocioException se o saldo for nulo, negativo ou exceder a precisão
   */
  public SaldoEstoque(Decimal quantidade) {
    this.quantidade = Validacao.quantidade(quantidade, true);
  }

  /**
   * @return quantidade disponível, sem permitir alteração direta do estado
   */
  public Decimal getQuantidade() {
    return quantidade;
  }

  /**
   * Acrescenta uma entrada ao saldo em memória. A persistência cabe ao serviço de estoque.
   *
   * @param entrada quantidade positiva, com até três casas decimais
   * @throws RegraNegocioException se a entrada ou o saldo resultante exceder os limites
   */
  public void adicionar(Decimal entrada) {
    Validacao.quantidade(entrada, false);
    quantidade = Validacao.quantidade(quantidade.add(entrada), true);
  }

  /**
   * Retira material somente quando há saldo suficiente; em falha, preserva o saldo.
   *
   * @param saida quantidade positiva, com até três casas decimais
   * @throws RegraNegocioException se a quantidade for inválida ou superar o disponível
   */
  public void retirar(Decimal saida) {
    Validacao.quantidade(saida, false);
    if (saida.compareTo(quantidade) > 0)
      throw new RegraNegocioException("Saldo insuficiente para a retirada.");
    quantidade = quantidade.subtract(saida);
  }

  /**
   * Verifica a necessidade de reposição; saldo igual ao mínimo não dispara o alerta.
   *
   * @param minimo limite não negativo do produto
   * @return verdadeiro quando o saldo é estritamente menor que o mínimo
   * @throws RegraNegocioException se o mínimo for inválido
   */
  public boolean abaixoDoMinimo(Decimal minimo) {
    return quantidade.compareTo(Validacao.quantidade(minimo, true)) < 0;
  }
}
