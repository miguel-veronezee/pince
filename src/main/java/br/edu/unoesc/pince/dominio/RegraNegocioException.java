package br.edu.unoesc.pince.dominio;

/** Uma operação recusada pelas regras do domínio, antes de confirmar a transação. */
public class RegraNegocioException extends RuntimeException {
  public RegraNegocioException(String mensagem) {
    super(mensagem);
  }
}
