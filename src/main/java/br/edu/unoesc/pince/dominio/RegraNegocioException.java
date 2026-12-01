package br.edu.unoesc.pince.dominio;

/** Uma operação recusada pelas regras do domínio, antes de confirmar a transação. */
public class RegraNegocioException extends RuntimeException {
  /**
   * Informa por que a operação foi recusada, com uma mensagem adequada à interface.
   *
   * @param mensagem orientação para corrigir os dados ou escolher outra operação
   */
  public RegraNegocioException(String mensagem) {
    super(mensagem);
  }
}
