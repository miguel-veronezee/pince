package br.edu.unoesc.pince.dominio;

import java.math.BigDecimal;

/** Encapsula o saldo: não existe setter que permita contornar entrada e saída. */
public final class SaldoEstoque {
    private BigDecimal quantidade;
    public SaldoEstoque(BigDecimal quantidade) { this.quantidade = Validacao.quantidade(quantidade, true); }
    public BigDecimal getQuantidade() { return quantidade; }
    public void adicionar(BigDecimal entrada) {
        Validacao.quantidade(entrada, false);
        quantidade = Validacao.quantidade(quantidade.add(entrada), true);
    }
    public void retirar(BigDecimal saida) {
        Validacao.quantidade(saida, false);
        if (saida.compareTo(quantidade) > 0) throw new RegraNegocioException("Saldo insuficiente para a retirada.");
        quantidade = quantidade.subtract(saida);
    }
    public boolean abaixoDoMinimo(BigDecimal minimo) {
        return quantidade.compareTo(Validacao.quantidade(minimo, true)) < 0;
    }
}
