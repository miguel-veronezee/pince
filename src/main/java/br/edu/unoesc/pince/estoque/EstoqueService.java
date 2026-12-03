package br.edu.unoesc.pince.estoque;

import br.edu.unoesc.pince.Pagina;
import br.edu.unoesc.pince.dominio.*;
import br.edu.unoesc.pince.dominio.Decimal;
import br.edu.unoesc.pince.persistencia.DecimalJdbc;
import br.edu.unoesc.pince.seguranca.Acesso;
import java.time.LocalDate;
import java.util.*;
import javax.sql.DataSource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Coordena consultas e movimentações; as procedures gravam os saldos e o histórico. */
@Service
public class EstoqueService {
  private final JdbcTemplate jdbc;
  private final Acesso acesso;

  /**
   * @param ds fonte de dados
   * @param acesso verificador do perfil do usuário autenticado
   */
  public EstoqueService(DataSource ds, Acesso acesso) {
    jdbc = new JdbcTemplate(ds);
    this.acesso = acesso;
  }

  /**
   * @return lotes com o nome do produto e o saldo, para listas de seleção
   */
  public List<Map<String, Object>> lotes() {
    acesso.atual();
    return jdbc.queryForList(
        "SELECT l.id,l.id_produto,concat(p.nome,' · lote ',l.numero_lote,' (saldo ',"
            + "replace(trim_scale(l.quantidade)::text,'.',','),')') AS nome FROM lote l JOIN"
            + " produto p ON p.id=l.id_produto ORDER BY p.nome,l.numero_lote,l.id");
  }

  /**
   * @return identificador e nome de todos os produtos
   */
  public List<Map<String, Object>> produtos() {
    acesso.atual();
    return jdbc.queryForList("SELECT id,nome FROM produto ORDER BY nome,id");
  }

  /**
   * @return identificador e nome de todos os setores
   */
  public List<Map<String, Object>> setores() {
    acesso.atual();
    return jdbc.queryForList("SELECT id,nome FROM setor ORDER BY nome,id");
  }

  /**
   * Consulta o histórico de movimentações.
   *
   * @param lote filtro de lote, ou {@code null}
   * @param produto filtro de produto, ou {@code null}
   * @param setor filtro de setor, ou {@code null}
   * @param tipo {@code E}, {@code S} ou vazio
   * @param inicio data inicial inclusiva, ou {@code null}
   * @param fim data final inclusiva, ou {@code null}
   * @param pagina página desejada
   * @return página de movimentações
   * @throws RegraNegocioException se o período for inválido
   */
  @Transactional(
      readOnly = true,
      isolation = org.springframework.transaction.annotation.Isolation.REPEATABLE_READ)
  public Pagina<Map<String, Object>> consultar(
      Integer lote,
      Integer produto,
      Integer setor,
      String tipo,
      LocalDate inicio,
      LocalDate fim,
      long pagina) {
    acesso.atual();
    Validacao.periodo(inicio, fim);
    String from =
        " FROM movimentacao m JOIN lote l ON l.id=m.id_lote JOIN produto p ON p.id=l.id_produto"
            + " JOIN usuario u ON u.id=m.id_usuario JOIN setor s ON s.id=m.id_setor WHERE 1=1";
    var args = new ArrayList<Object>();
    if (lote != null) {
      Validacao.identificador(lote, "Lote");
      from += " AND l.id=?";
      args.add(lote);
    }
    if (produto != null) {
      Validacao.identificador(produto, "Produto");
      from += " AND p.id=?";
      args.add(produto);
    }
    if (setor != null) {
      Validacao.identificador(setor, "Setor");
      from += " AND s.id=?";
      args.add(setor);
    }
    if (tipo != null && !tipo.isBlank()) {
      if (!"E".equals(tipo) && !"S".equals(tipo)) throw new RegraNegocioException("Tipo inválido.");
      from += " AND m.tipo=?";
      args.add(tipo);
    }
    if (inicio != null) {
      from += " AND m.data_movimentacao>=?";
      args.add(java.sql.Timestamp.valueOf(inicio.atStartOfDay()));
    }
    if (fim != null) {
      from += " AND m.data_movimentacao<?";
      args.add(java.sql.Timestamp.valueOf(fim.plusDays(1).atStartOfDay()));
    }
    long total = jdbc.queryForObject("SELECT count(*)" + from, Long.class, args.toArray());
    long atual = Math.min(Math.max(1, pagina), Math.max(1, (total + 19) / 20));
    args.add((atual - 1) * 20);
    return new Pagina<>(
        jdbc.queryForList(
            "SELECT m.id,p.nome AS"
                + " produto,l.numero_lote,m.tipo,m.quantidade,m.valor_unitario_movimentado,m.data_movimentacao,u.nome"
                + " AS responsavel,s.nome AS setor"
                + from
                + " ORDER BY m.data_movimentacao DESC,m.id DESC LIMIT 20 OFFSET ?",
            args.toArray()),
        atual,
        20,
        total);
  }

  /**
   * Registra entrada ou saída para um operador autorizado na mesma transação dos saldos. A
   * procedure revalida os dados sob bloqueio e trata reenvios pela chave da operação.
   *
   * @param tipo E para entrada ou S para saída
   * @param lote identificador do lote movimentado
   * @param setor setor responsável pela entrada ou destinatário da saída
   * @param quantidade quantidade positiva, com até três casas decimais
   * @param valor preço da entrada; na saída prevalece o custo médio do lote
   * @param chave UUID mantido em reenvios da mesma operação
   * @return identificador da movimentação criada ou já existente
   * @throws RegraNegocioException se os dados, saldo, custo ou validade impedirem a operação
   */
  @Transactional
  public long movimentar(
      String tipo, Integer lote, Integer setor, Decimal quantidade, Decimal valor, UUID chave) {
    var usuario = acesso.exigir("OPERADOR");
    validar(lote, setor, quantidade, chave);
    if (!"E".equals(tipo) && !"S".equals(tipo)) throw new RegraNegocioException("Tipo inválido.");
    if (tipo.equals("E")) Validacao.dinheiro(valor);
    // A procedure revalida sob bloqueio; o Java antecipa a mensagem de erro para a interface.
    if (jdbc.queryForObject(
            "SELECT count(*) FROM movimentacao WHERE chave_operacao=?", Long.class, chave)
        == 0) {
      var dados =
          jdbc.queryForList(
              "SELECT quantidade,custo_medio,data_de_vencimento FROM lote WHERE id=?", lote);
      if (dados.isEmpty()) throw new RegraNegocioException("Lote inexistente.");
      var l = dados.getFirst();
      if (l.get("custo_medio") == null)
        throw new RegraNegocioException(
            "O administrador precisa informar o custo inicial deste lote.");
      var saldo = new SaldoEstoque(Decimal.de(l.get("quantidade")));
      if (tipo.equals("S")) {
        saldo.retirar(quantidade);
        if (l.get("data_de_vencimento") != null
            && ((java.sql.Date) l.get("data_de_vencimento"))
                .toLocalDate()
                .isBefore(LocalDate.now()))
          throw new RegraNegocioException("Não é permitido retirar de lote vencido.");
      } else saldo.adicionar(quantidade);
    }
    if (tipo.equals("E"))
      jdbc.update(
          "CALL registrar_entrada(?,?,?,?,?,?,NULL)",
          lote,
          usuario.id(),
          setor,
          DecimalJdbc.parametro(quantidade),
          DecimalJdbc.parametro(valor),
          chave);
    else
      jdbc.update(
          "CALL registrar_saida(?,?,?,?,?)",
          lote,
          usuario.id(),
          setor,
          DecimalJdbc.parametro(quantidade),
          chave);
    return jdbc.queryForObject(
        "SELECT id FROM movimentacao WHERE chave_operacao=?", Long.class, chave);
  }

  private void validar(Integer lote, Integer setor, Decimal quantidade, UUID chave) {
    Validacao.identificador(lote, "Lote");
    Validacao.identificador(setor, "Setor");
    Validacao.quantidade(quantidade, false);
    if (chave == null) throw new RegraNegocioException("Chave da operação ausente.");
    if (jdbc.queryForObject("SELECT count(*) FROM setor WHERE id=?", Long.class, setor) == 0)
      throw new RegraNegocioException("Setor inexistente.");
  }

  /**
   * Permite ao administrador informar uma única vez o custo de um lote legado sem custo. A
   * definição e sua auditoria são confirmadas juntas.
   *
   * @param lote identificador do lote com custo ainda nulo
   * @param custo custo inicial não negativo
   * @throws RegraNegocioException se o lote não existir, já tiver custo ou o valor for inválido
   */
  @Transactional
  public void definirCusto(Integer lote, Decimal custo) {
    var usuario = acesso.exigir("ADMINISTRADOR");
    Validacao.identificador(lote, "Lote");
    Validacao.dinheiro(custo);
    var dados = jdbc.queryForList("SELECT custo_medio FROM lote WHERE id=? FOR UPDATE", lote);
    if (dados.isEmpty() || dados.getFirst().get("custo_medio") != null)
      throw new RegraNegocioException(
          "Somente lote sem custo inicial pode receber esta definição.");
    jdbc.update("UPDATE lote SET custo_medio=? WHERE id=?", DecimalJdbc.parametro(custo), lote);
    jdbc.update(
        "INSERT INTO auditoria_custo_inicial(id_lote,id_usuario,custo) VALUES(?,?,?)",
        lote,
        usuario.id(),
        DecimalJdbc.parametro(custo));
  }

  /**
   * @return lotes que ainda não possuem custo inicial (somente administrador)
   */
  public List<Map<String, Object>> custosPendentes() {
    acesso.exigir("ADMINISTRADOR");
    return jdbc.queryForList(
        "SELECT l.id,p.nome,l.numero_lote,l.quantidade FROM lote l JOIN produto p ON"
            + " p.id=l.id_produto WHERE l.custo_medio IS NULL ORDER BY l.id");
  }

  /**
   * Consulta a disponibilidade dos produtos e sua localização física.
   *
   * @param busca parte do nome do produto (até 100 caracteres)
   * @param semEstoque restringe aos produtos com saldo zero
   * @param pagina página desejada
   * @return página de produtos com saldo e localização
   * @throws RegraNegocioException se a busca for longa demais
   */
  @Transactional(
      readOnly = true,
      isolation = org.springframework.transaction.annotation.Isolation.REPEATABLE_READ)
  public Pagina<Map<String, Object>> disponibilidade(
      String busca, boolean semEstoque, long pagina) {
    acesso.atual();
    String termo = busca == null ? "" : busca.trim();
    if (termo.length() > 100) throw new RegraNegocioException("Busca muito longa.");
    termo = "%" + termo.replace("!", "!!").replace("%", "!%").replace("_", "!_") + "%";
    String from =
        " FROM produto p JOIN localizacao l ON l.id=p.id_localizacao WHERE p.nome ILIKE ? ESCAPE"
            + " '!'"
            + (semEstoque ? " AND p.estoque_atual=0" : "");
    long total = jdbc.queryForObject("SELECT count(*)" + from, Long.class, termo);
    long atual = Math.min(Math.max(1, pagina), Math.max(1, (total + 19) / 20));
    return new Pagina<>(
        jdbc.queryForList(
            "SELECT p.id,p.nome,p.estoque_atual,p.estoque_minimo,concat(l.galpao,' / ',l.corredor,'"
                + " / ',l.prateleira,' / ',l.posicao) AS localizacao,(SELECT"
                + " string_agg(concat('Lote ',lt.numero_lote,': ',loc.galpao,' / ',loc.corredor,' /"
                + " ',loc.prateleira,' / ',loc.posicao,' · saldo ',"
                + "replace(trim_scale(lt.quantidade)::text,'.',',')), '|' ORDER BY"
                + " lt.id) FROM lote lt JOIN localizacao loc ON loc.id=lt.id_localizacao WHERE"
                + " lt.id_produto=p.id) AS lotes"
                + from
                + " ORDER BY p.id LIMIT 20 OFFSET ?",
            termo,
            (atual - 1) * 20),
        atual,
        20,
        total);
  }
}
