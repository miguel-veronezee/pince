package br.edu.unoesc.pince.compra;

import br.edu.unoesc.pince.Pagina;
import br.edu.unoesc.pince.dominio.*;
import br.edu.unoesc.pince.dominio.Decimal;
import br.edu.unoesc.pince.persistencia.DecimalJdbc;
import br.edu.unoesc.pince.seguranca.Acesso;
import java.util.*;
import javax.sql.DataSource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Mantém pedidos e recebimentos para gestores, preservando saldos e autoria na mesma transação. */
@Service
public class CompraService {
  private final JdbcTemplate jdbc;
  private final Acesso acesso;

  /**
   * @param ds fonte de dados
   * @param acesso verificador do perfil do usuário autenticado
   */
  public CompraService(DataSource ds, Acesso acesso) {
    jdbc = new JdbcTemplate(ds);
    this.acesso = acesso;
  }

  private void autor() {
    var u = acesso.exigir("GESTOR");
    jdbc.queryForObject(
        "SELECT set_config('pince.usuario_id',?,true)", String.class, Integer.toString(u.id()));
  }

  /**
   * Abre um pedido com seu primeiro item e registra o autor para a auditoria do banco.
   *
   * @param fornecedor fornecedor já vinculado ao produto
   * @param produto produto do primeiro item
   * @param quantidade quantidade positiva solicitada
   * @param preco preço unitário não negativo
   * @return identificador do novo pedido
   * @throws RegraNegocioException se os valores ou o vínculo de fornecimento forem inválidos
   */
  @Transactional
  public int criar(int fornecedor, int produto, Decimal quantidade, Decimal preco) {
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
        DecimalJdbc.parametro(quantidade),
        DecimalJdbc.parametro(preco));
    return id;
  }

  private void validarItem(int fornecedor, int produto, Decimal quantidade, Decimal preco) {
    new PedidoCompra.Item(produto, quantidade, preco, Decimal.ZERO);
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

  /**
   * Adiciona ou altera um item de pedido ainda aberto.
   *
   * @param pedido pedido alterado
   * @param item item a alterar, ou {@code null} para adicionar
   * @param produto produto do item
   * @param quantidade quantidade positiva
   * @param preco preço unitário não negativo
   * @throws RegraNegocioException se o pedido não for editável ou o produto não for do fornecedor
   */
  @Transactional
  public void salvarItem(int pedido, Integer item, int produto, Decimal quantidade, Decimal preco) {
    autor();
    var p = bloquear(pedido);
    editavel(p);
    validarItem((Integer) p.get("id_fornecedor"), produto, quantidade, preco);
    if (item == null)
      jdbc.update(
          "INSERT INTO itempedido(id_pedido,id_produto,quantidade,preco_unitario) VALUES(?,?,?,?)",
          pedido,
          produto,
          DecimalJdbc.parametro(quantidade),
          DecimalJdbc.parametro(preco));
    else if (jdbc.update(
            "UPDATE itempedido SET id_produto=?,quantidade=?,preco_unitario=? WHERE id=? AND"
                + " id_pedido=?",
            produto,
            DecimalJdbc.parametro(quantidade),
            DecimalJdbc.parametro(preco),
            item,
            pedido)
        == 0) throw new RegraNegocioException("Item não pertence ao pedido.");
  }

  /**
   * Remove um item de pedido aberto; o pedido deve manter ao menos um item.
   *
   * @param pedido pedido alterado
   * @param item item removido
   * @throws RegraNegocioException se o pedido não for editável, tiver apenas este item ou o item
   *     não lhe pertencer
   */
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
                    Decimal.de(r.getString("quantidade")),
                    Decimal.de(r.getString("preco_unitario")),
                    Decimal.de(r.getString("quantidade_recebida"))),
            id);
    return new PedidoCompra(PedidoCompra.Status.valueOf(status), itens);
  }

  /**
   * Confirma ou cancela um pedido sob bloqueio; a mudança de estado gera auditoria.
   *
   * @param id pedido a atualizar
   * @param acao confirmar ou cancelar
   * @throws RegraNegocioException se o pedido for legado, inexistente ou a transição não for
   *     permitida
   */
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

  /**
   * Recebe parte ou todo o saldo de um item, registrando entrada e estado do pedido juntos.
   * Reenvios equivalentes mantêm a mesma movimentação; dados divergentes são recusados pelo banco.
   *
   * @param id pedido pendente ou parcialmente recebido
   * @param item item pertencente ao pedido
   * @param lote lote do produto comprado
   * @param setor setor responsável pelo recebimento
   * @param quantidade quantidade positiva que não ultrapasse o saldo pendente
   * @param chave identificador estável da operação para impedir duplicidade
   * @throws RegraNegocioException se vínculos, quantidade ou estado impedirem o recebimento
   */
  @Transactional
  public void receber(int id, int item, int lote, int setor, Decimal quantidade, UUID chave) {
    autor();
    var usuario = acesso.atual();
    Validacao.quantidade(quantidade, false);
    Validacao.identificador(lote, "Lote");
    Validacao.identificador(setor, "Setor");
    if (chave == null) throw new RegraNegocioException("Chave obrigatória.");
    // Mantém a ordem de bloqueios da procedure: chave da operação, pedido, item, produto e lote.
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
      if ((Decimal.de(linha.get("quantidade_recebida")))
              .add(quantidade)
              .compareTo(Decimal.de(linha.get("quantidade")))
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
        DecimalJdbc.parametro(quantidade),
        linha.get("preco_unitario"),
        chave,
        item);
    if (!repetida) {
      var pedido = dominio(id, p.get("status").toString());
      pedido.atualizarRecebimento();
      jdbc.update("UPDATE pedido SET status=? WHERE id=?", pedido.getStatus().name(), id);
    }
  }

  /**
   * Lista os pedidos, do mais recente para o mais antigo.
   *
   * @param pagina página desejada
   * @return página de pedidos com o nome do fornecedor
   */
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

  /**
   * @param id identificador do pedido
   * @return dados do pedido com o nome do fornecedor
   * @throws RegraNegocioException se o pedido não existir
   */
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

  /**
   * @param id identificador do pedido
   * @return itens do pedido, com produto e subtotal
   */
  public List<Map<String, Object>> itens(int id) {
    acesso.exigir("GESTOR");
    return jdbc.queryForList(
        "SELECT i.*,p.nome AS produto,round(i.quantidade*i.preco_unitario,2) AS subtotal FROM"
            + " itempedido i JOIN produto p ON p.id=i.id_produto WHERE i.id_pedido=? ORDER BY i.id",
        id);
  }

  /**
   * @param id identificador do pedido
   * @return mudanças de estado registradas pelo trigger de auditoria, com o responsável
   */
  public List<Map<String, Object>> auditoria(int id) {
    acesso.exigir("GESTOR");
    return jdbc.queryForList(
        "SELECT a.*,u.nome AS responsavel FROM auditoria_pedido a JOIN usuario u ON"
            + " u.id=a.id_usuario WHERE id_pedido=? ORDER BY a.id",
        id);
  }

  /**
   * @return identificador e nome de todos os produtos
   */
  public List<Map<String, Object>> produtos() {
    acesso.exigir("GESTOR");
    return jdbc.queryForList("SELECT id,nome FROM produto ORDER BY nome,id");
  }

  /**
   * Produtos vinculados a cada fornecedor, com o preço de aquisição cadastrado.
   *
   * @return vínculos com produto, fornecedor e preço
   */
  public List<Map<String, Object>> vinculos() {
    acesso.exigir("GESTOR");
    return jdbc.queryForList(
        "SELECT id_produto,id_fornecedor,preco_unitario_aquisicao AS preco FROM"
            + " produto_fornecedor");
  }

  /**
   * Produtos que o fornecedor do pedido pode fornecer.
   *
   * @param fornecedor identificador do fornecedor
   * @return produtos vinculados, com o preço de aquisição
   */
  public List<Map<String, Object>> produtosDoFornecedor(int fornecedor) {
    acesso.exigir("GESTOR");
    return jdbc.queryForList(
        "SELECT p.id,p.nome,pf.preco_unitario_aquisicao AS preco FROM produto p JOIN"
            + " produto_fornecedor pf ON pf.id_produto=p.id WHERE pf.id_fornecedor=? ORDER BY"
            + " p.nome,p.id",
        fornecedor);
  }

  /**
   * @return identificador e nome de todos os fornecedores
   */
  public List<Map<String, Object>> fornecedores() {
    acesso.exigir("GESTOR");
    return jdbc.queryForList("SELECT id,nome FROM fornecedor ORDER BY nome,id");
  }
}
