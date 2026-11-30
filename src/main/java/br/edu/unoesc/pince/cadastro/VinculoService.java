package br.edu.unoesc.pince.cadastro;

import br.edu.unoesc.pince.dominio.*;
import br.edu.unoesc.pince.seguranca.Acesso;
import java.math.BigDecimal;
import java.util.*;
import javax.sql.DataSource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class VinculoService {
  private final JdbcTemplate jdbc;
  private final Acesso acesso;

  public VinculoService(DataSource ds, Acesso acesso) {
    jdbc = new JdbcTemplate(ds);
    this.acesso = acesso;
  }

  public List<Map<String, Object>> listar() {
    acesso.exigir("OPERADOR");
    return jdbc.queryForList(
        "SELECT pf.*,p.nome AS produto,p.estoque_atual,p.estoque_minimo,f.nome AS fornecedor FROM"
            + " produto_fornecedor pf JOIN produto p ON p.id=pf.id_produto JOIN fornecedor f ON"
            + " f.id=pf.id_fornecedor ORDER BY p.id,f.id");
  }

  public List<Map<String, Object>> produtos() {
    acesso.exigir("OPERADOR");
    return jdbc.queryForList("SELECT id,nome FROM produto ORDER BY nome,id");
  }

  public List<Map<String, Object>> fornecedores() {
    acesso.exigir("OPERADOR");
    return jdbc.queryForList("SELECT id,nome FROM fornecedor ORDER BY nome,id");
  }

  @Transactional
  public void salvar(int produto, int fornecedor, BigDecimal preco, String referencia) {
    acesso.exigir("OPERADOR");
    Validacao.identificador(produto, "Produto");
    Validacao.identificador(fornecedor, "Fornecedor");
    Validacao.dinheiro(preco);
    referencia = Validacao.texto(referencia, "Referência", 50);
    if (jdbc.queryForObject(
            "SELECT count(*) FROM produto p,fornecedor f WHERE p.id=? AND f.id=?",
            Long.class,
            produto,
            fornecedor)
        == 0) throw new RegraNegocioException("Produto ou fornecedor inexistente.");
    jdbc.update(
        "INSERT INTO"
            + " produto_fornecedor(id_produto,id_fornecedor,preco_unitario_aquisicao,codigo_referencia_fornecedor)"
            + " VALUES(?,?,?,?) ON CONFLICT(id_produto,id_fornecedor) DO UPDATE SET"
            + " preco_unitario_aquisicao=excluded.preco_unitario_aquisicao,codigo_referencia_fornecedor=excluded.codigo_referencia_fornecedor",
        produto,
        fornecedor,
        preco,
        referencia);
  }
}
