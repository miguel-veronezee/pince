package br.edu.unoesc.pince;

import static org.junit.jupiter.api.Assertions.*;

import br.edu.unoesc.pince.cadastro.CadastroService;
import br.edu.unoesc.pince.dominio.*;
import br.edu.unoesc.pince.dominio.Decimal;
import br.edu.unoesc.pince.relatorio.*;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

class DominioTest {
  @Test
  void decimalPreservaPrecisaoEArredondaApenasNaApresentacao() {
    var valor = Decimal.valueOf("99999999999.995").add(Decimal.valueOf("0.010"));
    assertEquals("100000000000.005", valor.toString());
    var formato =
        new java.text.DecimalFormat(
            "#,##0.00",
            java.text.DecimalFormatSymbols.getInstance(java.util.Locale.of("pt", "BR")));
    assertEquals("100.000.000.000,01", valor.formatar(formato));
    assertEquals("5.2500", Decimal.valueOf("2.50").multiply(Decimal.valueOf("2.10")).toString());
  }

  @Test
  void pedidoSemRecebimentoContinuaPendente() {
    var pedido =
        new PedidoCompra(
            PedidoCompra.Status.PENDENTE,
            List.of(new PedidoCompra.Item(1, Decimal.TEN, Decimal.ONE, Decimal.ZERO)));
    pedido.atualizarRecebimento();
    assertEquals(PedidoCompra.Status.PENDENTE, pedido.getStatus());
  }

  @Test
  void recebimentoConsideraTodosOsItens() {
    var completo = new PedidoCompra.Item(1, Decimal.TEN, Decimal.ONE, Decimal.TEN);
    var pendente = new PedidoCompra.Item(2, Decimal.ONE, Decimal.ONE, Decimal.ZERO);
    var parcial = new PedidoCompra(PedidoCompra.Status.PENDENTE, List.of(completo, pendente));
    parcial.atualizarRecebimento();
    assertEquals(PedidoCompra.Status.PARCIAL, parcial.getStatus());
    var recebido = new PedidoCompra(PedidoCompra.Status.PARCIAL, List.of(completo));
    recebido.atualizarRecebimento();
    assertEquals(PedidoCompra.Status.RECEBIDO, recebido.getStatus());
  }

  @Test
  void saldoEncapsuladoNaoAceitaRetiradaInvalida() {
    var saldo = new SaldoEstoque(Decimal.valueOf("1.500"));
    saldo.retirar(Decimal.valueOf("0.250"));
    assertEquals(0, saldo.getQuantidade().compareTo(Decimal.valueOf("1.250")));
    assertThrows(RegraNegocioException.class, () -> saldo.retirar(Decimal.valueOf("2")));
    assertEquals(0, saldo.getQuantidade().compareTo(Decimal.valueOf("1.250")));
  }

  @Test
  void recusaEscalaSemArredondarSilenciosamente() {
    assertThrows(
        RegraNegocioException.class, () -> Validacao.quantidade(Decimal.valueOf("0.0001"), false));
    assertThrows(RegraNegocioException.class, () -> Validacao.dinheiro(Decimal.valueOf("1.001")));
    assertThrows(RegraNegocioException.class, () -> Validacao.quantidade(Decimal.ZERO, false));
  }

  @Test
  void cicloDeVidaPedido() {
    var item = new PedidoCompra.Item(1, Decimal.TEN, Decimal.valueOf("2.50"), Decimal.ZERO);
    var pedido = new PedidoCompra(PedidoCompra.Status.ABERTO, List.of(item));
    assertEquals(0, pedido.total().compareTo(Decimal.valueOf("25.00")));
    pedido.confirmar();
    assertEquals(PedidoCompra.Status.PENDENTE, pedido.getStatus());
    pedido.cancelar();
    assertThrows(RegraNegocioException.class, pedido::confirmar);
  }

  @Test
  void pedidoParcialNaoPodeCancelar() {
    var pedido =
        new PedidoCompra(
            PedidoCompra.Status.PARCIAL,
            List.of(new PedidoCompra.Item(1, Decimal.TEN, Decimal.ONE, Decimal.ONE)));
    assertThrows(RegraNegocioException.class, pedido::cancelar);
  }

  @Test
  void filtroValidaPeriodo() {
    assertThrows(
        RegraNegocioException.class,
        () -> new FiltroRelatorio(LocalDate.of(2026, 2, 1), LocalDate.of(2026, 1, 1), null, null));
  }

  @Test
  void csvEscapaDelimitadoresEFormulas() {
    assertEquals(
        "\"'=1+1\";\"texto;com;separador\";\"uma\"\"aspas\"\r\n",
        RelatorioService.linhaCsv(List.of("=1+1", "texto;com;separador", "uma\"aspas")));
  }

  @Test
  void cnpjAceitaExemploOficialERecusaDigitosErrados() {
    assertDoesNotThrow(() -> CadastroService.validarCnpj("00000000E08G12"));
    assertThrows(RegraNegocioException.class, () -> CadastroService.validarCnpj("00000000E08G13"));
  }

  @Test
  void relatoriosUsamMesmoContrato() {
    List<Relatorio> tipos =
        List.of(
            new RelatorioEstoqueMinimo(),
            new RelatorioSaidasPeriodo(),
            new RelatorioProdutosFornecedores(),
            new RelatorioConsumoCategoria());
    for (var tipo : tipos) {
      var consulta = tipo.preparar(new FiltroRelatorio(null, null, 7, null));
      assertTrue(consulta.sql().contains("?"));
      assertTrue(consulta.parametros().contains(7));
    }
  }
}
