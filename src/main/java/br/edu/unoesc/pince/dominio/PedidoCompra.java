package br.edu.unoesc.pince.dominio;

import java.math.BigDecimal;
import java.util.List;

/** Reúne os itens de uma compra e controla as transições permitidas para o pedido. */
public final class PedidoCompra {
  /** Etapas do pedido; recebimentos parciais impedem seu cancelamento. */
  public enum Status {
    /** Permite editar itens antes da confirmação. */
    ABERTO,
    /** Confirmado, ainda sem recebimentos. */
    PENDENTE,
    /** Recebeu parte das quantidades pedidas. */
    PARCIAL,
    /** Todos os itens foram recebidos integralmente. */
    RECEBIDO,
    /** Encerrado sem recebimentos. */
    CANCELADO
  }

  /**
   * Fotografia imutável de um item de compra.
   *
   * @param produto identificador positivo do produto
   * @param quantidade quantidade pedida, maior que zero
   * @param preco preço unitário não negativo, com até duas casas decimais
   * @param recebida quantidade já recebida, entre zero e a quantidade pedida
   */
  public record Item(int produto, BigDecimal quantidade, BigDecimal preco, BigDecimal recebida) {
    /**
     * Valida quantidades e preço antes de compor o pedido.
     *
     * @throws RegraNegocioException se algum valor violar os limites do item
     */
    public Item {
      Validacao.identificador(produto, "Produto");
      Validacao.quantidade(quantidade, false);
      Validacao.dinheiro(preco);
      Validacao.quantidade(recebida, true);
      if (recebida.compareTo(quantidade) > 0)
        throw new RegraNegocioException("Recebimento maior que a quantidade pedida.");
    }

    /**
     * @return valor total pedido para este item, sem arredondamento adicional
     */
    public BigDecimal subtotal() {
      return quantidade.multiply(preco);
    }
  }

  private Status status;
  private final List<Item> itens;

  /**
   * Reconstrói o pedido com uma cópia imutável dos itens. Confirmar exige ao menos um item.
   *
   * @param status etapa atual do pedido
   * @param itens itens e quantidades recebidas no momento da consulta
   */
  public PedidoCompra(Status status, List<Item> itens) {
    this.status = status;
    this.itens = List.copyOf(itens);
  }

  /**
   * @return etapa atual, alterada apenas pelas operações de negócio
   */
  public Status getStatus() {
    return status;
  }

  /**
   * @return soma dos subtotais pedidos, ou zero para uma lista vazia
   */
  public BigDecimal total() {
    return itens.stream().map(Item::subtotal).reduce(BigDecimal.ZERO, BigDecimal::add);
  }

  /**
   * Libera um pedido aberto para recebimento.
   *
   * @throws RegraNegocioException se o pedido não estiver aberto ou não tiver itens
   */
  public void confirmar() {
    if (status != Status.ABERTO || itens.isEmpty())
      throw new RegraNegocioException("Somente pedido aberto com itens pode ser confirmado.");
    status = Status.PENDENTE;
  }

  /**
   * Cancela um pedido aberto ou pendente que ainda não recebeu material.
   *
   * @throws RegraNegocioException se a etapa ou as quantidades recebidas impedirem o cancelamento
   */
  public void cancelar() {
    if (status != Status.ABERTO && status != Status.PENDENTE)
      throw new RegraNegocioException(
          "Pedido parcial, recebido ou cancelado não pode ser cancelado.");
    if (itens.stream().anyMatch(i -> i.recebida().signum() > 0))
      throw new RegraNegocioException("Pedido com recebimento não pode ser cancelado.");
    status = Status.CANCELADO;
  }

  /**
   * Recalcula a etapa a partir dos itens: parcial ou recebido. Sem recebimento, mantém a etapa. O
   * serviço reconstrói os itens após gravar a entrada e persiste a nova etapa na mesma transação.
   *
   * @throws RegraNegocioException se não houver itens ou o pedido não aguardar recebimento
   */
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
