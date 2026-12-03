package br.edu.unoesc.pince.cadastro;

import br.edu.unoesc.pince.dominio.*;
import br.edu.unoesc.pince.dominio.Decimal;
import br.edu.unoesc.pince.persistencia.DecimalJdbc;
import br.edu.unoesc.pince.seguranca.Acesso;
import java.util.*;
import javax.sql.DataSource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Gerencia o vínculo entre produtos e fornecedores, incluindo o preço de aquisição e o código de
 * referência usado pelo fornecedor.
 *
 * <p>Todas as operações exigem o perfil de operador (ou superior).
 */
@Service
public class VinculoService {
  private final JdbcTemplate jdbc;
  private final Acesso acesso;

  /**
   * @param ds fonte de dados usada nas consultas JDBC
   * @param acesso verificador de perfil do usuário autenticado
   */
  public VinculoService(DataSource ds, Acesso acesso) {
    jdbc = new JdbcTemplate(ds);
    this.acesso = acesso;
  }

  /**
   * Lista os vínculos com o nome do produto, o saldo e o fornecedor.
   *
   * @return uma linha por par produto/fornecedor, ordenada por produto e fornecedor
   */
  public List<Map<String, Object>> listar() {
    acesso.exigir("OPERADOR");
    return jdbc.queryForList(
        "SELECT pf.*,p.nome AS produto,p.estoque_atual,p.estoque_minimo,f.nome AS fornecedor FROM"
            + " produto_fornecedor pf JOIN produto p ON p.id=pf.id_produto JOIN fornecedor f ON"
            + " f.id=pf.id_fornecedor ORDER BY p.id,f.id");
  }

  /**
   * @return identificador e nome de todos os produtos, para seleção em formulários
   */
  public List<Map<String, Object>> produtos() {
    acesso.exigir("OPERADOR");
    return jdbc.queryForList("SELECT id,nome FROM produto ORDER BY nome,id");
  }

  /**
   * @return identificador e nome de todos os fornecedores, para seleção em formulários
   */
  public List<Map<String, Object>> fornecedores() {
    acesso.exigir("OPERADOR");
    return jdbc.queryForList("SELECT id,nome FROM fornecedor ORDER BY nome,id");
  }

  /**
   * Cria o vínculo ou atualiza preço e referência se ele já existir.
   *
   * @param produto identificador do produto
   * @param fornecedor identificador do fornecedor
   * @param preco preço unitário de aquisição, não negativo e com até duas casas decimais
   * @param referencia código do produto no catálogo do fornecedor (até 50 caracteres)
   * @throws br.edu.unoesc.pince.dominio.RegraNegocioException se algum dado for inválido ou se o
   *     produto ou o fornecedor não existir
   */
  @Transactional
  public void salvar(int produto, int fornecedor, Decimal preco, String referencia) {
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
        DecimalJdbc.parametro(preco),
        referencia);
  }
}
