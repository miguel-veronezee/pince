package br.edu.unoesc.pince.cadastro;

import br.edu.unoesc.pince.Pagina;
import br.edu.unoesc.pince.dominio.RegraNegocioException;
import java.util.*;
import javax.sql.DataSource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class CadastroRepository {
  private final JdbcTemplate jdbc;

  public CadastroRepository(DataSource ds) {
    jdbc = new JdbcTemplate(ds);
  }

  public Pagina<Map<String, Object>> listar(TipoCadastro tipo, long pagina) {
    String tabela = tipo.getTabela();
    long total = jdbc.queryForObject("SELECT count(*) FROM " + tabela, Long.class);
    long atual = Math.min(Math.max(1, pagina), Math.max(1, (total + 19) / 20));
    var dados =
        jdbc.queryForList(
            "SELECT * FROM " + tabela + " ORDER BY " + tipo.getChave() + " LIMIT 20 OFFSET ?",
            (atual - 1) * 20);
    return new Pagina<>(dados, atual, 20, total);
  }

  public Map<String, Object> buscar(TipoCadastro tipo, Object id, boolean bloquear) {
    var dados =
        jdbc.queryForList(
            "SELECT * FROM "
                + tipo.getTabela()
                + " WHERE "
                + tipo.getChave()
                + "=?"
                + (bloquear ? " FOR UPDATE" : ""),
            id);
    if (dados.isEmpty()) throw new RegraNegocioException("Registro não encontrado.");
    return dados.getFirst();
  }

  public void salvar(TipoCadastro tipo, Object id, LinkedHashMap<String, Object> valores) {
    var args = new ArrayList<>(valores.values());
    if (id == null) {
      if (tipo == TipoCadastro.PRODUTO) {
        valores.put("estoque_atual", 0);
        args.add(0);
      }
      if (tipo == TipoCadastro.LOTE) {
        valores.put("quantidade", 0);
        valores.put("custo_medio", 0);
        args.add(0);
        args.add(0);
      }
      jdbc.update(
          "INSERT INTO "
              + tipo.getTabela()
              + " ("
              + String.join(",", valores.keySet())
              + ") VALUES ("
              + String.join(",", Collections.nCopies(valores.size(), "?"))
              + ")",
          args.toArray());
    } else {
      args.add(id);
      jdbc.update(
          "UPDATE "
              + tipo.getTabela()
              + " SET "
              + String.join(",", valores.keySet().stream().map(c -> c + "=?").toList())
              + " WHERE "
              + tipo.getChave()
              + "=?",
          args.toArray());
    }
  }

  public void excluir(TipoCadastro tipo, Object id) {
    if (jdbc.update("DELETE FROM " + tipo.getTabela() + " WHERE " + tipo.getChave() + "=?", id)
        == 0) throw new RegraNegocioException("Registro não encontrado.");
  }

  public List<Map<String, Object>> opcoes(String referencia) {
    var tipo = TipoCadastro.porNome(referencia);
    String texto =
        switch (tipo) {
          case LOCALIZACAO -> "concat(galpao,' / ',corredor,' / ',prateleira,' / ',posicao)";
          case CEP -> "concat(codigo_cep,' - ',logradouro)";
          case LOTE -> "numero_lote";
          default -> "nome";
        };
    return jdbc.queryForList(
        "SELECT "
            + tipo.getChave()
            + " AS id,"
            + texto
            + " AS nome FROM "
            + tipo.getTabela()
            + " ORDER BY 2,1");
  }

  public boolean existe(String referencia, Object id) {
    var tipo = TipoCadastro.porNome(referencia);
    return jdbc.queryForObject(
        "SELECT EXISTS(SELECT 1 FROM " + tipo.getTabela() + " WHERE " + tipo.getChave() + "=?)",
        Boolean.class,
        id);
  }

  public boolean temMovimentosProduto(int id) {
    return jdbc.queryForObject(
        "SELECT EXISTS(SELECT 1 FROM movimentacao m JOIN lote l ON l.id=m.id_lote WHERE"
            + " l.id_produto=?)",
        Boolean.class,
        id);
  }

  public boolean temMovimentosLote(int id) {
    return jdbc.queryForObject(
        "SELECT EXISTS(SELECT 1 FROM movimentacao WHERE id_lote=?)", Boolean.class, id);
  }
}
