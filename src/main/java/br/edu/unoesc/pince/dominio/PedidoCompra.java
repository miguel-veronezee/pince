package br.edu.unoesc.pince.dominio;

import java.math.BigDecimal;
import java.util.List;

/** Agregado de compra: estado e itens so mudam por operacoes de negocio. */
public final class PedidoCompra {
  public enum Status {
    ABERTO,
    PENDENTE,
    PARCIAL,
    RECEBIDO,
    CANCELADO
  }

  public record Item(int produto, BigDecimal quantidade, BigDecimal preco, BigDecimal recebida) {
    public Item {
      Validacao.identificador(produto, "Produto");
      Validacao.quantidade(quantidade, false);
      Validacao.dinheiro(preco);
      Validacao.quantidade(recebida, true);
      if (recebida.compareTo(quantidade) > 0)
        throw new RegraNegocioException("Recebimento maior que a quantidade pedida.");
    }

    public BigDecimal subtotal() {
      return quantidade.multiply(preco);
    }
  }

  private Status status;
  private final List<Item> itens;

  public PedidoCompra(Status status, List<Item> itens) {
    this.status = status;
    this.itens = List.copyOf(itens);
  }

  public Status getStatus() {
    return status;
  }

  public BigDecimal total() {
    return itens.stream().map(Item::subtotal).reduce(BigDecimal.ZERO, BigDecimal::add);
  }

  public void confirmar() {
    if (status != Status.ABERTO || itens.isEmpty())
      throw new RegraNegocioException("Somente pedido aberto com itens pode ser confirmado.");
    status = Status.PENDENTE;
  }

  public void cancelar() {
    if (status != Status.ABERTO && status != Status.PENDENTE)
      throw new RegraNegocioException(
          "Pedido parcial, recebido ou cancelado não pode ser cancelado.");
    if (itens.stream().anyMatch(i -> i.recebida().signum() > 0))
      throw new RegraNegocioException("Pedido com recebimento não pode ser cancelado.");
    status = Status.CANCELADO;
  }

  public void atualizarRecebimento() {
    if (status != Status.PENDENTE && status != Status.PARCIAL)
      throw new RegraNegocioException("Pedido não está aguardando recebimento.");
    if (itens.isEmpty()) throw new RegraNegocioException("Pedido sem itens.");
    if (itens.stream().noneMatch(i -> i.recebida().signum() > 0)) return;
    status =
        itens.stream().allMatch(i -> i.recebida().compareTo(i.quantidade()) == 0)
            ? Status.RECEBIDO
            : Status.PARCIAL;
  }
}
