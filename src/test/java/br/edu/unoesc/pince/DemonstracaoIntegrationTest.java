package br.edu.unoesc.pince;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import br.edu.unoesc.pince.dominio.Decimal;
import java.util.UUID;
import javax.sql.DataSource;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles({"test", "demonstracao"})
@Transactional
class DemonstracaoIntegrationTest {
  @Autowired MockMvc mvc;
  @Autowired DataSource ds;

  @Test
  void telasAbertasSemLogin() throws Exception {
    for (String rota :
        new String[] {
          "/",
          "/consultas",
          "/css/pince.css",
          "/favicon.svg",
          "/cadastros",
          "/cadastros/produto/formulario",
          "/cadastros/fornecedor",
          "/disponibilidade",
          "/estoque",
          "/historico",
          "/pedidos",
          "/relatorios"
        }) {
      mvc.perform(get(rota)).andExpect(status().isOk());
    }
    mvc.perform(get("/login")).andExpect(redirectedUrl("/"));
    mvc.perform(get("/usuarios")).andExpect(status().isForbidden());
    mvc.perform(post("/cadastros/categoria").param("nome", "Sem CSRF"))
        .andExpect(status().isForbidden());
  }

  @Test
  void inicioSimplesEConsultasPreservadas() throws Exception {
    mvc.perform(get("/"))
        .andExpect(status().isOk())
        .andExpect(content().string(org.hamcrest.Matchers.containsString("Controle de estoque")))
        .andExpect(
            content()
                .string(org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString("<table"))))
        .andExpect(
            content().string(org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString("—"))));
    mvc.perform(get("/consultas").param("tipo", "INVALIDO"))
        .andExpect(status().isOk())
        .andExpect(
            content().string(org.hamcrest.Matchers.containsString("Selecione todos os tipos")));
    mvc.perform(get("/consultas").param("produto", "PRODUTO_INEXISTENTE_987654"))
        .andExpect(status().isOk())
        .andExpect(
            content().string(org.hamcrest.Matchers.containsString("Nenhum registro encontrado")));
  }

  @Test
  void cargaSqlMantemIntegridadeESemDuplicar() throws Exception {
    var jdbc = new JdbcTemplate(ds);
    assertEquals(
        "pince_validacao_20261102", jdbc.queryForObject("SELECT current_database()", String.class));
    String carga =
        java.nio.file.Files.readString(java.nio.file.Path.of("sql/06_dados_demonstracao.sql"));
    String validacao =
        java.nio.file.Files.readString(
            java.nio.file.Path.of("src/test/resources/sql/verificar-carga.sql"));
    jdbc.execute(carga);
    jdbc.execute(validacao);
    String contagens =
        """
        SELECT table_name,(xpath('/row/c/text()',query_to_xml(
          format('SELECT count(*) AS c FROM %I.%I',table_schema,table_name),false,true,'')))[1]::text AS total
        FROM information_schema.tables WHERE table_schema='public' AND table_type='BASE TABLE' ORDER BY table_name
        """;
    var antes = jdbc.queryForList(contagens);
    jdbc.execute(carga);
    jdbc.execute(validacao);
    assertEquals(antes, jdbc.queryForList(contagens));
  }

  @Test
  void produtoEMovimentacaoPersistemSemAutenticacaoManual() throws Exception {
    var jdbc = new JdbcTemplate(ds);
    assertEquals(
        "pince_validacao_20261102", jdbc.queryForObject("SELECT current_database()", String.class));
    String codigo = UUID.randomUUID().toString().substring(0, 8);
    int categoria =
        jdbc.queryForObject(
            "INSERT INTO categoria(nome) VALUES(?) RETURNING id", Integer.class, codigo);
    int unidade =
        jdbc.queryForObject(
            "INSERT INTO unidade_medida(sigla,nome) VALUES(?,?) RETURNING id",
            Integer.class,
            codigo,
            codigo);
    int local =
        jdbc.queryForObject(
            "INSERT INTO localizacao(galpao,corredor,prateleira,posicao) VALUES(?,'1','1','1')"
                + " RETURNING id",
            Integer.class,
            codigo);
    int setor =
        jdbc.queryForObject(
            "INSERT INTO setor(nome,centro_custo) VALUES(?,?) RETURNING id",
            Integer.class,
            codigo,
            codigo);
    mvc.perform(
            post("/cadastros/produto")
                .with(csrf())
                .param("nome", "Produto demonstração")
                .param("descricao", "Teste")
                .param("codigo_barras", codigo)
                .param("estoque_minimo", "1")
                .param("id_categoria", "" + categoria)
                .param("id_unidade_medida", "" + unidade)
                .param("id_localizacao", "" + local))
        .andExpect(redirectedUrl("/cadastros/produto"));
    int produto =
        jdbc.queryForObject("SELECT id FROM produto WHERE codigo_barras=?", Integer.class, codigo);
    int lote =
        jdbc.queryForObject(
            "INSERT INTO lote(numero_lote,quantidade,custo_medio,id_produto,id_localizacao)"
                + " VALUES(?,0,0,?,?) RETURNING id",
            Integer.class,
            codigo,
            produto,
            local);
    mvc.perform(
            post("/estoque")
                .with(csrf())
                .param("tipo", "E")
                .param("lote", "" + lote)
                .param("setor", "" + setor)
                .param("quantidade", "5")
                .param("valor", "2.50")
                .param("chave", UUID.randomUUID().toString()))
        .andExpect(redirectedUrl("/historico?lote=" + lote));
    assertEquals(
        0,
        Decimal.valueOf("5")
            .compareTo(
                Decimal.de(
                    jdbc.queryForObject(
                        "SELECT estoque_atual FROM produto WHERE id=?", String.class, produto))));
    assertEquals(
        "demonstracao.local",
        jdbc.queryForObject(
            "SELECT u.login FROM movimentacao m JOIN usuario u ON u.id=m.id_usuario WHERE"
                + " m.id_lote=?",
            String.class,
            lote));
  }
}
