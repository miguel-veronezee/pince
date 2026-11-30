package br.edu.unoesc.pince.compra;

import br.edu.unoesc.pince.Pagina;
import br.edu.unoesc.pince.dominio.*;
import br.edu.unoesc.pince.seguranca.Acesso;
import java.math.BigDecimal;
import java.util.*;
import javax.sql.DataSource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CompraService {
  private final JdbcTemplate jdbc;
  private final Acesso acesso;

  public CompraService(DataSource ds, Acesso acesso) {
    jdbc = new JdbcTemplate(ds);
    this.acesso = acesso;
  }

  private void autor() {
    var u = acesso.exigir("GESTOR");
    jdbc.queryForObject(
        "SELECT set_config('pince.usuario_id',?,true)", String.class, Integer.toString(u.id()));
  }

  @Transactional
  public int criar(int fornecedor, int produto, BigDecimal quantidade, BigDecimal preco) {
    autor();
    validarItem(fornecedor, produto, quantidade, preco);
    int id =
        jdbc.queryForObject(
            "INSERT INTO pedido(data_pedido,status,id_fornecedor,legado)"
                + " VALUES(localtimestamp,'ABERTO',?,false) RETURNING id",
            Integer.class,
            fornecedor);
    jdbc.update(
        "INSERT INTO itempedido(id_pedido,id_produto,quantidade,preco_unitario) VALUES(?,?,?,?)",
        id,
        produto,
        quantidade,
        preco);
    return id;
  }

  private void validarItem(int fornecedor, int produto, BigDecimal quantidade, BigDecimal preco) {
    new PedidoCompra.Item(produto, quantidade, preco, BigDecimal.ZERO);
    Validacao.identificador(fornecedor, "Fornecedor");
    if (jdbc.queryForObject(
            "SELECT count(*) FROM produto_fornecedor WHERE id_produto=? AND id_fornecedor=?",
            Long.class,
            produto,
            fornecedor)
        == 0) throw new RegraNegocioException("Associe primeiro o produto ao fornecedor.");
  }

  private Map<String, Object> bloquear(int id) {
    var p = jdbc.queryForList("SELECT * FROM pedido WHERE id=? FOR UPDATE", id);
    if (p.isEmpty()) throw new RegraNegocioException("Pedido não encontrado.");
    return p.getFirst();
  }

  private void editavel(Map<String, Object> p) {
    if (Boolean.TRUE.equals(p.get("legado")))
      throw new RegraNegocioException(
          "Pedido anterior à migração é somente consulta até reconciliação dos recebimentos.");
    if (!"ABERTO".equals(p.get("status")))
      throw new RegraNegocioException("Somente pedidos abertos permitem editar itens.");
  }

  @Transactional
  public void salvarItem(
      int pedido, Integer item, int produto, BigDecimal quantidade, BigDecimal preco) {
    autor();
    var p = bloquear(pedido);
    editavel(p);
    validarItem((Integer) p.get("id_fornecedor"), produto, quantidade, preco);
    if (item == null)
      jdbc.update(
          "INSERT INTO itempedido(id_pedido,id_produto,quantidade,preco_unitario) VALUES(?,?,?,?)",
          pedido,
          produto,
          quantidade,
          preco);
    else if (jdbc.update(
            "UPDATE itempedido SET id_produto=?,quantidade=?,preco_unitario=? WHERE id=? AND"
                + " id_pedido=?",
            produto,
            quantidade,
            preco,
            item,
            pedido)
        == 0) throw new RegraNegocioException("Item não pertence ao pedido.");
  }

  @Transactional
  public void excluirItem(int pedido, int item) {
    autor();
    editavel(bloquear(pedido));
    if (jdbc.queryForObject("SELECT count(*) FROM itempedido WHERE id_pedido=?", Long.class, pedido)
        <= 1) throw new RegraNegocioException("O pedido deve manter pelo menos um item.");
    if (jdbc.update("DELETE FROM itempedido WHERE id=? AND id_pedido=?", item, pedido) == 0)
      throw new RegraNegocioException("Item não pertence ao pedido.");
  }

  private PedidoCompra dominio(int id, String status) {
    var itens =
        jdbc.query(
            "SELECT * FROM itempedido WHERE id_pedido=?",
            (r, n) ->
                new PedidoCompra.Item(
                    r.getInt("id_produto"),
                    r.getBigDecimal("quantidade"),
                    r.getBigDecimal("preco_unitario"),
                    r.getBigDecimal("quantidade_recebida")),
            id);
    return new PedidoCompra(PedidoCompra.Status.valueOf(status), itens);
  }

  @Transactional
  public void transicionar(int id, String acao) {
    autor();
    var p = bloquear(id);
    if (Boolean.TRUE.equals(p.get("legado")))
      throw new RegraNegocioException("Pedido legado é somente consulta.");
    var pedido = dominio(id, p.get("status").toString());
    if ("confirmar".equals(acao)) pedido.confirmar();
    else if ("cancelar".equals(acao)) pedido.cancelar();
    else throw new RegraNegocioException("Ação inválida.");
    jdbc.update("UPDATE pedido SET status=? WHERE id=?", pedido.getStatus().name(), id);
  }

  @Transactional
  public void receber(int id, int item, int lote, int setor, BigDecimal quantidade, UUID chave) {
    autor();
    var usuario = acesso.atual();
    Validacao.quantidade(quantidade, false);
    Validacao.identificador(lote, "Lote");
    Validacao.identificador(setor, "Setor");
    if (chave == null) throw new RegraNegocioException("Chave obrigatória.");
    // Ordem de bloqueios: chave da operacao, pedido, item, produto e lote, igual a procedure.
    jdbc.queryForObject(
        "SELECT pg_advisory_xact_lock(hashtextextended(?::text,0))",
        Object.class,
        chave.toString());
    var p = bloquear(id);
    var itens = jdbc.queryForList("SELECT * FROM itempedido WHERE id=? AND id_pedido=?", item, id);
    if (itens.isEmpty()) throw new RegraNegocioException("Item não pertence ao pedido.");
    var linha = itens.getFirst();
    boolean repetida =
        jdbc.queryForObject(
                "SELECT count(*) FROM movimentacao WHERE chave_operacao=?", Long.class, chave)
            > 0;
    if (!repetida) {
      if (Boolean.TRUE.equals(p.get("legado"))
          || !Set.of("PENDENTE", "PARCIAL").contains(p.get("status")))
        throw new RegraNegocioException("Pedido não está disponível para recebimento.");
      if (((BigDecimal) linha.get("quantidade_recebida"))
              .add(quantidade)
              .compareTo((BigDecimal) linha.get("quantidade"))
          > 0) throw new RegraNegocioException("Quantidade maior que o saldo pendente do item.");
      if (jdbc.queryForObject(
              "SELECT count(*) FROM lote WHERE id=? AND id_produto=?",
              Long.class,
              lote,
              linha.get("id_produto"))
          == 0) throw new RegraNegocioException("O lote não pertence ao produto do item.");
    }
    jdbc.update(
        "CALL registrar_entrada(?,?,?,?,?,?,?)",
        lote,
        usuario.id(),
        setor,
        quantidade,
        linha.get("preco_unitario"),
        chave,
        item);
    if (!repetida) {
      var pedido = dominio(id, p.get("status").toString());
      pedido.atualizarRecebimento();
      jdbc.update("UPDATE pedido SET status=? WHERE id=?", pedido.getStatus().name(), id);
    }
  }

  @Transactional(
      readOnly = true,
      isolation = org.springframework.transaction.annotation.Isolation.REPEATABLE_READ)
  public Pagina<Map<String, Object>> listar(long pagina) {
    acesso.exigir("GESTOR");
    long total = jdbc.queryForObject("SELECT count(*) FROM pedido", Long.class);
    long atual = Math.min(Math.max(1, pagina), Math.max(1, (total + 19) / 20));
    return new Pagina<>(
        jdbc.queryForList(
            "SELECT p.*,f.nome AS fornecedor FROM pedido p JOIN fornecedor f ON"
                + " f.id=p.id_fornecedor ORDER BY p.id DESC LIMIT 20 OFFSET ?",
            (atual - 1) * 20),
        atual,
        20,
        total);
  }

  public Map<String, Object> detalhe(int id) {
    acesso.exigir("GESTOR");
    var p =
        jdbc.queryForList(
            "SELECT p.*,f.nome AS fornecedor FROM pedido p JOIN fornecedor f ON"
                + " f.id=p.id_fornecedor WHERE p.id=?",
            id);
    if (p.isEmpty()) throw new RegraNegocioException("Pedido não encontrado.");
    return p.getFirst();
  }

  public List<Map<String, Object>> itens(int id) {
    acesso.exigir("GESTOR");
    return jdbc.queryForList(
        "SELECT i.*,p.nome AS produto,round(i.quantidade*i.preco_unitario,2) AS subtotal FROM"
            + " itempedido i JOIN produto p ON p.id=i.id_produto WHERE i.id_pedido=? ORDER BY i.id",
        id);
  }

  public List<Map<String, Object>> auditoria(int id) {
    acesso.exigir("GESTOR");
    return jdbc.queryForList(
        "SELECT a.*,u.nome AS responsavel FROM auditoria_pedido a JOIN usuario u ON"
            + " u.id=a.id_usuario WHERE id_pedido=? ORDER BY a.id",
        id);
  }

  public List<Map<String, Object>> produtos() {
    acesso.exigir("GESTOR");
    return jdbc.queryForList("SELECT id,nome FROM produto ORDER BY nome,id");
  }

  public List<Map<String, Object>> fornecedores() {
    acesso.exigir("GESTOR");
    return jdbc.queryForList("SELECT id,nome FROM fornecedor ORDER BY nome,id");
  }
}
