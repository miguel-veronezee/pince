package br.edu.unoesc.pince.dominio;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Validações executadas no servidor, independentemente do conteúdo enviado pelo HTML. */
public final class Validacao {
  private Validacao() {}

  /**
   * Remove espaços das extremidades e valida um texto obrigatório.
   *
   * @param valor texto recebido, podendo ser nulo
   * @param campo nome legível usado na mensagem de erro
   * @param limite comprimento máximo aceito
   * @return texto preenchido, sem espaços nas extremidades
   * @throws RegraNegocioException se estiver vazio ou exceder o limite
   */
  public static String texto(String valor, String campo, int limite) {
    String texto = valor == null ? "" : valor.trim();
    if (texto.isEmpty()) throw new RegraNegocioException(campo + " é obrigatório.");
    if (texto.length() > limite)
      throw new RegraNegocioException(campo + " deve ter no máximo " + limite + " caracteres.");
    return texto;
  }

  /**
   * Normaliza um campo opcional; ausência de conteúdo é representada por null.
   *
   * @param valor texto recebido
   * @param campo nome usado na mensagem de erro
   * @param limite comprimento máximo aceito quando preenchido
   * @return texto normalizado ou null
   * @throws RegraNegocioException se o conteúdo ultrapassar o limite
   */
  public static String opcional(String valor, String campo, int limite) {
    return valor == null || valor.isBlank() ? null : texto(valor, campo, limite);
  }

  /**
   * Verifica se um identificador foi informado, sem consultar sua existência no banco.
   *
   * @param id identificador recebido
   * @param campo nome da entidade para a mensagem de erro
   * @return identificador positivo
   * @throws RegraNegocioException se for nulo, zero ou negativo
   */
  public static int identificador(Integer id, String campo) {
    if (id == null || id <= 0) throw new RegraNegocioException(campo + " deve ser selecionado.");
    return id;
  }

  /**
   * Valida uma quantidade compatível com numeric(14,3), sem arredondá-la.
   *
   * @param valor quantidade recebida
   * @param permiteZero true para saldos; false para movimentações
   * @return o próprio valor, após validação
   * @throws RegraNegocioException se o valor violar sinal, precisão ou escala
   */
  public static BigDecimal quantidade(BigDecimal valor, boolean permiteZero) {
    return decimal(valor, "Quantidade", 14, 3, permiteZero);
  }

  /**
   * Valida preço não negativo compatível com numeric(10,2).
   *
   * @param valor preço informado
   * @return o valor original, sem arredondamento
   * @throws RegraNegocioException se for nulo ou incompatível com os limites
   */
  public static BigDecimal dinheiro(BigDecimal valor) {
    return decimal(valor, "Valor", 10, 2, true);
  }

  /**
   * Confere os limites de uma coluna decimal antes de enviar o valor ao banco. Zeros à direita não
   * contam como casas decimais excedentes.
   *
   * @param valor número a validar
   * @param campo nome usado na mensagem de erro
   * @param precisao total de dígitos permitido pela coluna
   * @param escala número máximo de casas decimais
   * @param permiteZero indica se zero é válido
   * @return o valor original
   * @throws RegraNegocioException se for nulo, negativo ou exceder os limites
   */
  public static BigDecimal decimal(
      BigDecimal valor, String campo, int precisao, int escala, boolean permiteZero) {
    if (valor == null || valor.signum() < 0 || (!permiteZero && valor.signum() == 0)) {
      throw new RegraNegocioException(
          campo + (permiteZero ? " não pode ter valor negativo." : " deve ser maior que zero."));
    }
    if (valor.stripTrailingZeros().scale() > escala
        || valor.compareTo(BigDecimal.TEN.pow(precisao - escala)) >= 0) {
      throw new RegraNegocioException(
          campo + " excede o tamanho ou as " + escala + " casas decimais permitidas.");
    }
    return valor;
  }

  /**
   * Converte números digitados no padrão brasileiro ("1.234,56" ou "10,5") ou com ponto decimal
   * ("10.5"). Espaços e o prefixo R$ são ignorados.
   *
   * @param texto valor digitado, podendo ser nulo ou vazio
   * @param campo nome usado na mensagem de erro
   * @return número convertido ou null quando vazio
   * @throws RegraNegocioException se o texto não representar um número
   */
  public static BigDecimal numero(String texto, String campo) {
    if (texto == null || texto.isBlank()) return null;
    String limpo = texto.replace("R$", "").replaceAll("\\s", "");
    if (limpo.contains(",")) limpo = limpo.replace(".", "").replace(',', '.');
    try {
      return new BigDecimal(limpo);
    } catch (NumberFormatException ex) {
      throw new RegraNegocioException(
          campo + " possui formato inválido. Use números como 10 ou 10,5.");
    }
  }

  /**
   * Valida a ordem das datas e o intervalo de anos aceito pelos formulários.
   *
   * @param inicio limite inicial opcional; null deixa o início em aberto
   * @param fim limite final opcional; null deixa o fim em aberto
   * @throws RegraNegocioException se início superar fim ou algum ano sair de 1 a 9999
   */
  public static void periodo(LocalDate inicio, LocalDate fim) {
    if ((inicio != null && (inicio.getYear() < 1 || inicio.getYear() > 9999))
        || (fim != null && (fim.getYear() < 1 || fim.getYear() > 9999))) {
      throw new RegraNegocioException("Informe datas entre os anos 0001 e 9999.");
    }
    if (inicio != null && fim != null && inicio.isAfter(fim)) {
      throw new RegraNegocioException("A data inicial não pode ser posterior à data final.");
    }
  }
}
