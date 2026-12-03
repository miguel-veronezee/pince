package br.edu.unoesc.pince.dominio;

import java.math.BigInteger;
import java.text.DecimalFormat;
import java.util.regex.Pattern;

/** Decimal exato representado por um inteiro e uma escala de base dez. */
public record Decimal(BigInteger inteiro, int scale) implements Comparable<Decimal> {
  private static final Pattern NUMERO =
      Pattern.compile("([+-]?)([0-9]*)(?:\\.([0-9]*))?(?:[eE]([+-]?[0-9]+))?");
  private static final BigInteger BASE = BigInteger.TEN;
  public static final Decimal ZERO = new Decimal(BigInteger.ZERO, 0);
  public static final Decimal ONE = new Decimal(BigInteger.ONE, 0);
  public static final Decimal TEN = new Decimal(BASE, 0);

  public Decimal {
    java.util.Objects.requireNonNull(inteiro);
    if (scale < 0 || scale > 1000) throw new NumberFormatException("Escala decimal inválida.");
  }

  public static Decimal valueOf(String texto) {
    var partes = NUMERO.matcher(texto);
    if (texto.length() > 1024 || !partes.matches())
      throw new NumberFormatException("Número decimal inválido.");
    String fracao = partes.group(3) == null ? "" : partes.group(3);
    String digitos = partes.group(2) + fracao;
    if (digitos.isEmpty()) throw new NumberFormatException("Número decimal inválido.");
    int expoente = partes.group(4) == null ? 0 : Integer.parseInt(partes.group(4));
    if (expoente < -1000 || expoente > 1000)
      throw new NumberFormatException("Expoente decimal inválido.");
    int escala = fracao.length() - expoente;
    var valor = new BigInteger(partes.group(1) + digitos);
    if (escala < 0) return new Decimal(valor.multiply(BASE.pow(-escala)), 0);
    return new Decimal(valor, escala);
  }

  public static Decimal de(Object valor) {
    return valor == null
        ? null
        : valor instanceof Decimal decimal ? decimal : valueOf(valor.toString());
  }

  public Decimal add(Decimal outro) {
    int escala = Math.max(scale, outro.scale);
    return new Decimal(naEscala(escala).add(outro.naEscala(escala)), escala);
  }

  public Decimal subtract(Decimal outro) {
    return add(new Decimal(outro.inteiro.negate(), outro.scale));
  }

  public Decimal multiply(Decimal outro) {
    return new Decimal(inteiro.multiply(outro.inteiro), scale + outro.scale);
  }

  public Decimal pow(int expoente) {
    return new Decimal(inteiro.pow(expoente), scale * expoente);
  }

  public int signum() {
    return inteiro.signum();
  }

  public Decimal stripTrailingZeros() {
    if (signum() == 0) return ZERO;
    int escala = scale;
    BigInteger valor = inteiro;
    while (escala > 0) {
      var partes = valor.divideAndRemainder(BASE);
      if (partes[1].signum() != 0) break;
      valor = partes[0];
      escala--;
    }
    return new Decimal(valor, escala);
  }

  private BigInteger naEscala(int escala) {
    return inteiro.multiply(BASE.pow(escala - scale));
  }

  @Override
  public int compareTo(Decimal outro) {
    int escala = Math.max(scale, outro.scale);
    return naEscala(escala).compareTo(outro.naEscala(escala));
  }

  /** Formata sem converter para ponto flutuante, com arredondamento de metade para cima. */
  public String formatar(DecimalFormat formato) {
    int casas = formato.getMaximumFractionDigits();
    var valor = this;
    if (scale > casas) {
      var divisor = BASE.pow(scale - casas);
      var partes = inteiro.divideAndRemainder(divisor);
      var arredondado = partes[0];
      if (partes[1].abs().shiftLeft(1).compareTo(divisor) >= 0)
        arredondado = arredondado.add(BigInteger.valueOf(signum()));
      valor = new Decimal(arredondado, casas);
    }
    String[] partes = separar(valor.inteiro.abs().toString(), valor.scale);
    return resultadoFormatado(formato, valor, partes);
  }

  private static String resultadoFormatado(DecimalFormat formato, Decimal valor, String[] partes) {
    var inteiros = (DecimalFormat) formato.clone();
    inteiros.setMinimumFractionDigits(0);
    inteiros.setMaximumFractionDigits(0);
    String prefixo =
        valor.signum() < 0 ? String.valueOf(formato.getDecimalFormatSymbols().getMinusSign()) : "";
    String fracao = partes[1].replaceFirst("0+$", "");
    fracao += "0".repeat(Math.max(0, formato.getMinimumFractionDigits() - fracao.length()));
    return prefixo
        + inteiros.format(new BigInteger(partes[0]))
        + (fracao.isEmpty()
            ? ""
            : formato.getDecimalFormatSymbols().getDecimalSeparator() + fracao);
  }

  private static String[] separar(String digitos, int escala) {
    digitos = "0".repeat(Math.max(0, escala + 1 - digitos.length())) + digitos;
    int corte = digitos.length() - escala;
    return new String[] {digitos.substring(0, corte), digitos.substring(corte)};
  }

  @Override
  public String toString() {
    var partes = separar(inteiro.abs().toString(), scale);
    return (signum() < 0 ? "-" : "") + partes[0] + (scale == 0 ? "" : "." + partes[1]);
  }
}
