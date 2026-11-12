package br.edu.unoesc.pince.dominio;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Validações executadas no servidor, independentemente do conteúdo enviado pelo HTML. */
public final class Validacao {
    private Validacao() { }
    public static String texto(String valor, String campo, int limite) {
        String texto = valor == null ? "" : valor.trim();
        if (texto.isEmpty()) throw new RegraNegocioException(campo + " é obrigatório.");
        if (texto.length() > limite) throw new RegraNegocioException(campo + " deve ter no máximo " + limite + " caracteres.");
        return texto;
    }
    public static String opcional(String valor, String campo, int limite) {
        return valor == null || valor.isBlank() ? null : texto(valor, campo, limite);
    }
    public static int identificador(Integer id, String campo) {
        if (id == null || id <= 0) throw new RegraNegocioException(campo + " deve ser selecionado.");
        return id;
    }
    public static BigDecimal quantidade(BigDecimal valor, boolean permiteZero) {
        return decimal(valor, "Quantidade", 14, 3, permiteZero);
    }
    public static BigDecimal dinheiro(BigDecimal valor) {
        return decimal(valor, "Valor", 10, 2, true);
    }
    public static BigDecimal decimal(BigDecimal valor, String campo, int precisao, int escala, boolean permiteZero) {
        if (valor == null || valor.signum() < 0 || (!permiteZero && valor.signum() == 0)) {
            throw new RegraNegocioException(campo + (permiteZero ? " não pode ser negativo." : " deve ser maior que zero."));
        }
        if (valor.stripTrailingZeros().scale() > escala || valor.compareTo(BigDecimal.TEN.pow(precisao - escala)) >= 0) {
            throw new RegraNegocioException(campo + " excede o tamanho ou as " + escala + " casas decimais permitidas.");
        }
        return valor;
    }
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
