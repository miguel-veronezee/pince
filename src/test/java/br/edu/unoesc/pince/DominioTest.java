package br.edu.unoesc.pince;

import static org.junit.jupiter.api.Assertions.*;

import br.edu.unoesc.pince.cadastro.CadastroService;
import br.edu.unoesc.pince.dominio.*;
import br.edu.unoesc.pince.relatorio.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

class DominioTest {
  @Test
  void pedidoSemRecebimentoContinuaPendente() {
    var pedido =
        new PedidoCompra(
            PedidoCompra.Status.PENDENTE,
            List.of(new PedidoCompra.Item(1, BigDecimal.TEN, BigDecimal.ONE, BigDecimal.ZERO)));
    pedido.atualizarRecebimento();
    assertEquals(PedidoCompra.Status.PENDENTE, pedido.getStatus());
  }

  @Test
  void recebimentoConsideraTodosOsItens() {
    var completo = new PedidoCompra.Item(1, BigDecimal.TEN, BigDecimal.ONE, BigDecimal.TEN);
    var pendente = new PedidoCompra.Item(2, BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ZERO);
    var parcial = new PedidoCompra(PedidoCompra.Status.PENDENTE, List.of(completo, pendente));
    parcial.atualizarRecebimento();
    assertEquals(PedidoCompra.Status.PARCIAL, parcial.getStatus());
    var recebido = new PedidoCompra(PedidoCompra.Status.PARCIAL, List.of(completo));
    recebido.atualizarRecebimento();
    assertEquals(PedidoCompra.Status.RECEBIDO, recebido.getStatus());
  }

  @Test
  void saldoEncapsuladoNaoAceitaRetiradaInvalida() {
    var saldo = new SaldoEstoque(new BigDecimal("1.500"));
    saldo.retirar(new BigDecimal("0.250"));
    assertEquals(0, saldo.getQuantidade().compareTo(new BigDecimal("1.250")));
    assertThrows(RegraNegocioException.class, () -> saldo.retirar(new BigDecimal("2")));
    assertEquals(0, saldo.getQuantidade().compareTo(new BigDecimal("1.250")));
  }

  @Test
  void recusaEscalaSemArredondarSilenciosamente() {
    assertThrows(
        RegraNegocioException.class, () -> Validacao.quantidade(new BigDecimal("0.0001"), false));
    assertThrows(RegraNegocioException.class, () -> Validacao.dinheiro(new BigDecimal("1.001")));
    assertThrows(RegraNegocioException.class, () -> Validacao.quantidade(BigDecimal.ZERO, false));
  }

  @Test
  void cicloDeVidaPedido() {
    var item = new PedidoCompra.Item(1, BigDecimal.TEN, new BigDecimal("2.50"), BigDecimal.ZERO);
    var pedido = new PedidoCompra(PedidoCompra.Status.ABERTO, List.of(item));
    assertEquals(0, pedido.total().compareTo(new BigDecimal("25.00")));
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
            List.of(new PedidoCompra.Item(1, BigDecimal.TEN, BigDecimal.ONE, BigDecimal.ONE)));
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
