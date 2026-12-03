package br.edu.unoesc.pince;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import br.edu.unoesc.pince.cadastro.*;
import br.edu.unoesc.pince.compra.CompraService;
import br.edu.unoesc.pince.consulta.ConsultaRepository;
import br.edu.unoesc.pince.dominio.*;
import br.edu.unoesc.pince.dominio.Decimal;
import br.edu.unoesc.pince.estoque.EstoqueService;
import br.edu.unoesc.pince.seguranca.*;
import java.util.*;
import javax.sql.DataSource;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class FluxosIntegrationTest {
  @Autowired br.edu.unoesc.pince.relatorio.RelatorioService relatorios;
  @Autowired ConsultaRepository consultas;

  private static final java.text.DecimalFormatSymbols BR =
      java.text.DecimalFormatSymbols.getInstance(Locale.of("pt", "BR"));

  /** Converte um número no formato brasileiro dos relatórios (1.234,50) em Decimal. */
  private static Decimal decimalBr(String texto) {
    return Decimal.valueOf(texto.replace(".", "").replace(',', '.'));
  }

  /** Reproduz o formato brasileiro aplicado pelo serviço aos valores numéricos dos relatórios. */
  private static String formatarBr(Decimal valor) {
    var formato = new java.text.DecimalFormat(valor.scale() == 2 ? "#,##0.00" : "#,##0.###", BR);
    formato.setRoundingMode(java.math.RoundingMode.HALF_UP);
    return valor.formatar(formato);
  }

  @Test
  void relatoriosExibemNomeDoProdutoEFiltramCsv() {
    jdbc.update(
        "UPDATE produto SET nome='Nome identificável',descricao='Descrição diferente' WHERE id=?",
        produto);
    var filtro = new br.edu.unoesc.pince.relatorio.FiltroRelatorio(null, null, produto, null);
    for (String codigo : List.of("estoque-minimo", "fornecimento")) {
      var pagina = relatorios.gerar(codigo, filtro, Long.MAX_VALUE);
      assertEquals(1, pagina.numero());
      assertEquals(1, pagina.totalRegistros());
      assertEquals("Nome identificável", pagina.registros().getFirst().get(1));
      String csv =
          new String(relatorios.exportar(codigo, filtro), java.nio.charset.StandardCharsets.UTF_8);
      assertTrue(csv.contains("Nome identificável"));
      assertFalse(csv.contains("Descrição diferente"));
    }
  }

  @Test
  void parametrosInvalidosSaoRecusadosSemGravar() {
    assertThrows(
        RegraNegocioException.class,
        () -> estoque.movimentar(null, lote, setor, Decimal.ONE, Decimal.ONE, UUID.randomUUID()));
    int pedido = compras.criar(fornecedor, produto, Decimal.ONE, Decimal.ONE);
    assertThrows(RegraNegocioException.class, () -> compras.transicionar(pedido, null));
    assertEquals("ABERTO", compras.detalhe(pedido).get("status"));
    assertEquals(0, saldo().signum());
  }

  @Test
  void detalheDoPedidoRenderizaItensEAuditoria() throws Exception {
    int pedido = compras.criar(fornecedor, produto, Decimal.ONE, Decimal.ONE);
    SecurityContextHolder.clearContext();
    var autenticacao =
        mvc.perform(post("/login").with(csrf()).param("username", login).param("password", senha))
            .andExpect(redirectedUrl("/"))
            .andReturn();
    var sessao = (MockHttpSession) autenticacao.getRequest().getSession(false);
    mvc.perform(get("/pedidos/" + pedido).session(sessao))
        .andExpect(status().isOk())
        .andExpect(view().name("compra/detalhe"))
        .andExpect(model().attributeExists("itens", "auditoria", "chave"));
  }

  @Test
  void tamanhoDePaginaInvalidoTemMensagemClara() {
    assertThrows(RegraNegocioException.class, () -> consultas.categorias(1, 0));
    assertThrows(RegraNegocioException.class, () -> consultas.categorias(1, 101));
  }

  @Autowired DataSource ds;
  @Autowired EstoqueService estoque;
  @Autowired CompraService compras;
  @Autowired CadastroService cadastros;
  @Autowired UsuarioService usuarios;
  @Autowired PasswordEncoder encoder;
  @Autowired MockMvc mvc;
  JdbcTemplate jdbc;
  int produto, lote, setor, fornecedor, usuario;
  String login;
  final String senha = "TesteIntegracao!2026";

  @BeforeEach
  void preparar() {
    jdbc = new JdbcTemplate(ds);
    assertEquals(
        "pince_validacao_20261102", jdbc.queryForObject("SELECT current_database()", String.class));
    String sufixo = UUID.randomUUID().toString().substring(0, 8);
    login = "teste_" + sufixo;
    usuario =
        jdbc.queryForObject(
            "INSERT INTO usuario(nome,login,senha,ativo,nivel_acesso)"
                + " VALUES('Teste',?,?,true,'ADMINISTRADOR') RETURNING id",
            Integer.class,
            login,
            encoder.encode(senha));
    autenticar();
    int categoria =
        jdbc.queryForObject(
            "INSERT INTO categoria(nome) VALUES(?) RETURNING id", Integer.class, "Teste " + sufixo);
    int unidade =
        jdbc.queryForObject(
            "INSERT INTO unidade_medida(sigla,nome) VALUES(?,'Teste') RETURNING id",
            Integer.class,
            sufixo);
    int local =
        jdbc.queryForObject(
            "INSERT INTO localizacao(galpao,corredor,prateleira,posicao) VALUES(?,'1','1','1')"
                + " RETURNING id",
            Integer.class,
            sufixo);
    setor =
        jdbc.queryForObject(
            "INSERT INTO setor(nome,centro_custo) VALUES(?,?) RETURNING id",
            Integer.class,
            "Teste " + sufixo,
            sufixo);
    fornecedor =
        jdbc.queryForObject(
            "INSERT INTO fornecedor(cnpj,nome,descricao) VALUES(?,?,'Teste') RETURNING id",
            Integer.class,
            "T" + sufixo,
            "Teste " + sufixo);
    produto =
        jdbc.queryForObject(
            "INSERT INTO"
                + " produto(nome,descricao,codigo_barras,estoque_atual,estoque_minimo,id_categoria,id_unidade_medida,id_localizacao)"
                + " VALUES('Teste','Teste',?,0,1,?,?,?) RETURNING id",
            Integer.class,
            sufixo,
            categoria,
            unidade,
            local);
    lote =
        jdbc.queryForObject(
            "INSERT INTO lote(numero_lote,quantidade,custo_medio,id_produto,id_localizacao)"
                + " VALUES(?,0,0,?,?) RETURNING id",
            Integer.class,
            sufixo,
            produto,
            local);
    jdbc.update(
        "INSERT INTO"
            + " produto_fornecedor(id_produto,id_fornecedor,preco_unitario_aquisicao,codigo_referencia_fornecedor)"
            + " VALUES(?,?,2.50,'teste')",
        produto,
        fornecedor);
  }

  void autenticar() {
    SecurityContextHolder.getContext()
        .setAuthentication(new UsernamePasswordAuthenticationToken(login, null, List.of()));
  }

  @AfterEach
  void limpar() {
    SecurityContextHolder.clearContext();
  }

  Decimal saldo() {
    return Decimal.de(
        jdbc.queryForObject("SELECT quantidade FROM lote WHERE id=?", String.class, lote));
  }

  @Test
  void entradaSaidaEIdempotencia() {
    UUID chave = UUID.randomUUID();
    long id =
        estoque.movimentar(
            "E", lote, setor, Decimal.valueOf("10.500"), Decimal.valueOf("2.50"), chave);
    assertEquals(
        id,
        estoque.movimentar(
            "E", lote, setor, Decimal.valueOf("10.500"), Decimal.valueOf("2.50"), chave));
    estoque.movimentar("S", lote, setor, Decimal.valueOf("0.500"), null, UUID.randomUUID());
    assertEquals(0, saldo().compareTo(Decimal.TEN));
    assertEquals(
        0,
        saldo()
            .compareTo(
                Decimal.de(
                    jdbc.queryForObject(
                        "SELECT estoque_atual FROM produto WHERE id=?", String.class, produto))));
    assertEquals(
        2L,
        jdbc.queryForObject("SELECT count(*) FROM movimentacao WHERE id_lote=?", Long.class, lote));
  }

  @Test
  void saldoInsuficienteNaoGrava() {
    assertThrows(
        RegraNegocioException.class,
        () -> estoque.movimentar("S", lote, setor, Decimal.ONE, null, UUID.randomUUID()));
    assertEquals(0, saldo().signum());
    assertEquals(
        0L,
        jdbc.queryForObject("SELECT count(*) FROM movimentacao WHERE id_lote=?", Long.class, lote));
  }

  @Test
  void procedureFazRollbackQuandoSetorInvalido() {
    assertThrows(
        org.springframework.dao.DataAccessException.class,
        () ->
            jdbc.update(
                "CALL registrar_entrada(?,?,?,?,?,?,NULL)",
                lote,
                usuario,
                -1,
                Decimal.ONE,
                Decimal.ONE,
                UUID.randomUUID()));
  }

  @Test
  void recebimentoParcialIntegralEAuditoria() {
    int pedido = compras.criar(fornecedor, produto, Decimal.TEN, Decimal.valueOf("2.50"));
    compras.transicionar(pedido, "confirmar");
    int item =
        jdbc.queryForObject("SELECT id FROM itempedido WHERE id_pedido=?", Integer.class, pedido);
    UUID primeira = UUID.randomUUID();
    compras.receber(pedido, item, lote, setor, Decimal.valueOf("4"), primeira);
    assertEquals("PARCIAL", compras.detalhe(pedido).get("status"));
    compras.receber(pedido, item, lote, setor, Decimal.valueOf("4"), primeira);
    assertEquals(0, saldo().compareTo(Decimal.valueOf("4")));
    compras.receber(pedido, item, lote, setor, Decimal.valueOf("6"), UUID.randomUUID());
    assertEquals("RECEBIDO", compras.detalhe(pedido).get("status"));
    assertEquals(0, saldo().compareTo(Decimal.TEN));
    assertEquals(4, compras.auditoria(pedido).size());
    assertThrows(RegraNegocioException.class, () -> compras.transicionar(pedido, "cancelar"));
  }

  @Test
  void operadorNaoGerenciaUsuarios() {
    jdbc.update("UPDATE usuario SET nivel_acesso='OPERADOR' WHERE id=?", usuario);
    assertThrows(org.springframework.security.access.AccessDeniedException.class, usuarios::listar);
  }

  @Test
  void contaDesativadaNaoOpera() {
    jdbc.update("UPDATE usuario SET ativo=false WHERE id=?", usuario);
    assertThrows(
        org.springframework.security.access.AccessDeniedException.class,
        () -> estoque.movimentar("E", lote, setor, Decimal.ONE, Decimal.ONE, UUID.randomUUID()));
  }

  @Test
  void validacaoCadastroNaoDependeDoHtml() {
    assertThrows(
        RegraNegocioException.class,
        () ->
            cadastros.salvar(TipoCadastro.CATEGORIA, null, Map.of("nome", " ", "descricao", "x")));
  }

  @Test
  void loginCsrfELogout() throws Exception {
    SecurityContextHolder.clearContext();
    var autenticacao =
        mvc.perform(post("/login").with(csrf()).param("username", login).param("password", senha))
            .andExpect(status().is3xxRedirection())
            .andReturn();
    var sessao = (MockHttpSession) autenticacao.getRequest().getSession(false);
    mvc.perform(get("/usuarios").session(sessao)).andExpect(status().isOk());
    mvc.perform(post("/cadastros/categoria").session(sessao).param("nome", "Sem token"))
        .andExpect(status().isForbidden());
    mvc.perform(post("/logout").session(sessao).with(csrf()))
        .andExpect(status().is3xxRedirection());
    mvc.perform(get("/usuarios")).andExpect(status().is3xxRedirection());
    mvc.perform(get("/css/pince.css")).andExpect(status().isOk());
  }

  @Test
  @org.springframework.transaction.annotation.Transactional(
      propagation = org.springframework.transaction.annotation.Propagation.NOT_SUPPORTED)
  void retiradasConcorrentesNaoGeramSaldoNegativo() throws Exception {
    estoque.movimentar("E", lote, setor, Decimal.TEN, Decimal.ONE, UUID.randomUUID());
    var executor = java.util.concurrent.Executors.newFixedThreadPool(2);
    var largada = new java.util.concurrent.CountDownLatch(1);
    java.util.concurrent.Callable<Boolean> retirar =
        () -> {
          autenticar();
          try {
            largada.await();
            estoque.movimentar("S", lote, setor, Decimal.valueOf("7"), null, UUID.randomUUID());
            return true;
          } catch (RegraNegocioException | org.springframework.dao.DataAccessException ex) {
            return false;
          } finally {
            SecurityContextHolder.clearContext();
          }
        };
    try {
      var a = executor.submit(retirar);
      var b = executor.submit(retirar);
      largada.countDown();
      int sucessos =
          (a.get(20, java.util.concurrent.TimeUnit.SECONDS) ? 1 : 0)
              + (b.get(20, java.util.concurrent.TimeUnit.SECONDS) ? 1 : 0);
      assertEquals(1, sucessos);
      assertEquals(0, saldo().compareTo(Decimal.valueOf("3")));
      assertEquals(
          2L,
          jdbc.queryForObject(
              "SELECT count(*) FROM movimentacao WHERE id_lote=?", Long.class, lote));
    } finally {
      executor.shutdownNow();
    }
  }

  @Test
  void reenvioComDadosDiferentesERecusado() {
    var chave = UUID.randomUUID();
    estoque.movimentar("E", lote, setor, Decimal.ONE, Decimal.ONE, chave);
    assertThrows(
        org.springframework.dao.DataAccessException.class,
        () -> estoque.movimentar("E", lote, setor, Decimal.TEN, Decimal.ONE, chave));
  }

  @Test
  void usuarioDesativadoPerdeSessao() throws Exception {
    SecurityContextHolder.clearContext();
    var resultado =
        mvc.perform(post("/login").with(csrf()).param("username", login).param("password", senha))
            .andExpect(status().is3xxRedirection())
            .andReturn();
    var sessao = (MockHttpSession) resultado.getRequest().getSession(false);
    jdbc.update("UPDATE usuario SET ativo=false WHERE id=?", usuario);
    mvc.perform(get("/usuarios").session(sessao))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/login?expired"));
  }

  @Test
  void consultasDeRelatorioPassamPelasViews() {
    var filtro = new br.edu.unoesc.pince.relatorio.FiltroRelatorio(null, null, produto, null);
    var views =
        Map.of(
            "estoque-minimo", "public.vw_estoque_minimo",
            "saidas", "public.vw_saidas",
            "fornecimento", "public.vw_produtos_fornecedores",
            "consumo", "public.vw_saidas");
    for (var entrada : views.entrySet()) {
      var consulta = relatorios.encontrar(entrada.getKey()).preparar(filtro);
      assertTrue(consulta.sql().contains(entrada.getValue()), entrada.getKey());
      assertTrue(consulta.parametros().contains(produto));
    }
  }

  @Test
  void viewsDeRelatorioComJuncoesConferemComOsRelatorios() {
    String abaixoDoMinimo =
        "SELECT count(*) FROM vw_relatorio_estoque_minimo WHERE id_produto=? AND"
            + " quantidade_faltante=1";
    assertEquals(1, jdbc.queryForObject(abaixoDoMinimo, Integer.class, produto));
    estoque.movimentar("E", lote, setor, Decimal.TEN, Decimal.valueOf("2.50"), UUID.randomUUID());
    estoque.movimentar("S", lote, setor, Decimal.valueOf("3"), null, UUID.randomUUID());
    assertEquals(0, jdbc.queryForObject(abaixoDoMinimo, Integer.class, produto));
    var saida =
        jdbc.queryForMap(
            "SELECT produto,setor,quantidade,valor_total FROM vw_relatorio_saidas WHERE"
                + " id_produto=?",
            produto);
    assertEquals("Teste", saida.get("produto"));
    assertEquals(0, Decimal.valueOf("3").compareTo(Decimal.de(saida.get("quantidade"))));
    assertEquals(0, Decimal.valueOf("7.50").compareTo(Decimal.de(saida.get("valor_total"))));
    var consumo =
        jdbc.queryForMap(
            "SELECT c.movimentos,c.quantidade,c.valor_total FROM vw_relatorio_consumo_categoria c"
                + " JOIN produto p ON p.id_categoria=c.id_categoria WHERE p.id=?",
            produto);
    assertEquals(1L, ((Number) consumo.get("movimentos")).longValue());
    assertEquals(0, Decimal.valueOf("7.50").compareTo(Decimal.de(consumo.get("valor_total"))));
    assertEquals(
        1,
        jdbc.queryForObject(
            "SELECT count(*) FROM vw_relatorio_produtos_fornecedores"
                + " WHERE id_produto=? AND id_fornecedor=?",
            Integer.class,
            produto,
            fornecedor));
  }

  @Test
  void viewsPreservamTotaisEFiltrosDeSaidaEConsumo() {
    estoque.movimentar("E", lote, setor, Decimal.TEN, Decimal.valueOf("2.50"), UUID.randomUUID());
    estoque.movimentar("S", lote, setor, Decimal.valueOf("3"), null, UUID.randomUUID());
    var filtro = new br.edu.unoesc.pince.relatorio.FiltroRelatorio(null, null, produto, setor);
    var saidas = relatorios.gerar("saidas", filtro, 1);
    assertEquals(1L, saidas.totalRegistros());
    assertEquals(
        0, Decimal.valueOf("7.50").compareTo(decimalBr(saidas.registros().getFirst().get(7))));
    var consumo = relatorios.gerar("consumo", filtro, 1);
    assertEquals(1L, consumo.totalRegistros());
    assertEquals(
        0, Decimal.valueOf("3").compareTo(decimalBr(consumo.registros().getFirst().get(5))));
    assertEquals(
        0, Decimal.valueOf("7.50").compareTo(decimalBr(consumo.registros().getFirst().get(4))));

    var foraDoPeriodo =
        new br.edu.unoesc.pince.relatorio.FiltroRelatorio(
            java.time.LocalDate.of(2000, 1, 1), java.time.LocalDate.of(2000, 1, 2), produto, setor);
    var outroSetor =
        new br.edu.unoesc.pince.relatorio.FiltroRelatorio(null, null, produto, Integer.MAX_VALUE);
    for (String codigo : List.of("saidas", "consumo")) {
      assertEquals(0L, relatorios.gerar(codigo, foraDoPeriodo, 1).totalRegistros());
      assertEquals(0L, relatorios.gerar(codigo, outroSetor, 1).totalRegistros());
    }
    // Compara as consultas anteriores com as views usando a mesma massa e filtros.
    var dia =
        jdbc.queryForObject(
                "SELECT data_movimentacao::date FROM movimentacao WHERE id_lote=? AND tipo='S'",
                java.sql.Date.class,
                lote)
            .toLocalDate();
    var noDia = new br.edu.unoesc.pince.relatorio.FiltroRelatorio(dia, dia, produto, setor);
    for (String codigo : List.of("estoque-minimo", "fornecimento", "saidas", "consumo")) {
      for (var selecionado : List.of(filtro, noDia, foraDoPeriodo, outroSetor)) {
        var consulta = relatorios.encontrar(codigo).preparar(selecionado);
        String anterior =
            consulta
                .sql()
                .replace(
                    "public.vw_estoque_minimo v JOIN public.produto p ON p.id=v.id",
                    "public.produto p")
                .replace("public.vw_saidas", "public.movimentacao")
                .replace(
                    "public.vw_produtos_fornecedores pf ON pf.id=p.id",
                    "public.produto_fornecedor pf ON pf.id_produto=p.id");
        var esperadas =
            jdbc.query(
                anterior,
                (rs, n) -> {
                  List<String> linha = new ArrayList<>();
                  for (int i = 1; i <= rs.getMetaData().getColumnCount(); i++) {
                    int tipo = rs.getMetaData().getColumnType(i);
                    if (rs.getString(i) == null) {
                      linha.add("");
                    } else if (tipo == java.sql.Types.NUMERIC || tipo == java.sql.Types.DECIMAL) {
                      linha.add(formatarBr(Decimal.de(rs.getString(i))));
                    } else {
                      linha.add(rs.getString(i));
                    }
                  }
                  return linha;
                },
                consulta.parametros().toArray());
        assertEquals(esperadas, relatorios.gerar(codigo, selecionado, 1).registros(), codigo);
        StringBuilder csv = new StringBuilder("\uFEFF");
        csv.append(
            br.edu.unoesc.pince.relatorio.RelatorioService.linhaCsv(
                relatorios.encontrar(codigo).getColunas()));
        for (var linha : esperadas)
          csv.append(br.edu.unoesc.pince.relatorio.RelatorioService.linhaCsv(linha));
        assertEquals(
            csv.toString(),
            new String(
                relatorios.exportar(codigo, selecionado), java.nio.charset.StandardCharsets.UTF_8));
      }
    }
  }
}
