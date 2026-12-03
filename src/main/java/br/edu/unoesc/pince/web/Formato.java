package br.edu.unoesc.pince.web;

import br.edu.unoesc.pince.dominio.Decimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Formatação brasileira usada pelos templates como {@code ${@fmt.quantidade(x)}}: vírgula decimal,
 * ponto de milhar e datas dd/MM/aaaa.
 */
@Component("fmt")
public class Formato {
  private static final Locale BR = Locale.of("pt", "BR");
  private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
  private static final DateTimeFormatter DATA_HORA =
      DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
  private final ZoneId fuso;

  /**
   * @param fuso identificador do fuso horário usado nas datas com instante
   */
  public Formato(@Value("${pince.fuso:America/Sao_Paulo}") String fuso) {
    this.fuso = ZoneId.of(fuso);
  }

  private static DecimalFormat padrao(String mascara) {
    var formato = new DecimalFormat(mascara, DecimalFormatSymbols.getInstance(BR));
    formato.setRoundingMode(RoundingMode.HALF_UP);
    return formato;
  }

  private static Decimal decimal(Object valor) {
    if (valor == null) return null;
    if (valor instanceof Decimal b) return b;
    if (valor instanceof Number n) return Decimal.valueOf(n.toString());
    try {
      return Decimal.valueOf(valor.toString().trim());
    } catch (NumberFormatException ex) {
      return null;
    }
  }

  /**
   * Quantidade com até três casas, sem zeros desnecessários: 1.234,5
   *
   * @param valor número ou texto numérico
   * @return texto formatado, ou o próprio valor se não for numérico
   */
  public String quantidade(Object valor) {
    var numero = decimal(valor);
    return numero == null ? texto(valor) : numero.formatar(padrao("#,##0.###"));
  }

  /**
   * Valor monetário com duas casas: 1.234,50
   *
   * @param valor número ou texto numérico
   * @return texto formatado, ou o próprio valor se não for numérico
   */
  public String dinheiro(Object valor) {
    var numero = decimal(valor);
    return numero == null ? texto(valor) : numero.formatar(padrao("#,##0.00"));
  }

  /**
   * Valor para preencher campos de formulário, com vírgula decimal e sem separador de milhar.
   *
   * @param valor número ou texto numérico
   * @return texto formatado, ou vazio se não for numérico
   */
  public String campo(Object valor) {
    var numero = decimal(valor);
    return numero == null ? "" : numero.formatar(padrao("0.######"));
  }

  /**
   * Data e hora no fuso configurado; datas puras ficam sem horário.
   *
   * @param valor data, data e hora ou instante
   * @return texto no formato brasileiro, ou {@code -} se nulo
   */
  public String data(Object valor) {
    if (valor == null) return "-";
    if (valor instanceof java.sql.Date d) return d.toLocalDate().format(DATA);
    if (valor instanceof LocalDate d) return d.format(DATA);
    if (valor instanceof java.sql.Timestamp t) return t.toLocalDateTime().format(DATA_HORA);
    if (valor instanceof LocalDateTime d) return d.format(DATA_HORA);
    if (valor instanceof OffsetDateTime d)
      return d.atZoneSameInstant(fuso).toLocalDateTime().format(DATA_HORA);
    if (valor instanceof java.time.Instant i) return i.atZone(fuso).format(DATA_HORA);
    return valor.toString();
  }

  /**
   * Rótulo legível do tipo de movimentação.
   *
   * @param valor {@code E} ou {@code S}
   * @return {@code Entrada}, {@code Saída} ou o valor original
   */
  public String tipo(Object valor) {
    return "E".equals(valor) ? "Entrada" : "S".equals(valor) ? "Saída" : texto(valor);
  }

  /**
   * Rótulo legível do perfil de acesso.
   *
   * @param valor código do perfil
   * @return nome do perfil ou o valor original
   */
  public String perfil(Object valor) {
    String p = valor == null ? "" : valor.toString().toUpperCase(Locale.ROOT);
    return switch (p) {
      case "ADMINISTRADOR" -> "Administrador";
      case "GESTOR" -> "Gestor";
      case "OPERADOR" -> "Operador";
      default -> texto(valor);
    };
  }

  /**
   * Rótulo legível do status do pedido.
   *
   * @param valor código do status
   * @return descrição do status ou o valor original
   */
  public String status(Object valor) {
    String s = valor == null ? "" : valor.toString();
    return switch (s) {
      case "ABERTO" -> "Aberto";
      case "PENDENTE" -> "Aguardando recebimento";
      case "PARCIAL" -> "Recebido parcialmente";
      case "RECEBIDO" -> "Recebido";
      case "CANCELADO" -> "Cancelado";
      default -> texto(valor);
    };
  }

  private static String texto(Object valor) {
    return valor == null ? "-" : valor.toString();
  }
}
