package br.edu.unoesc.pince;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import br.edu.unoesc.pince.configuracao.ConfiguracaoService.Preferencias;
import java.util.UUID;
import javax.sql.DataSource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/** Verifica persistência, isolamento por conta e autorização pelas rotas reais. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class ConfiguracaoIntegrationTest {
  private static final String SENHA = "ConfiguracaoTeste!2026";
  @Autowired MockMvc mvc;
  @Autowired DataSource ds;
  @Autowired PasswordEncoder encoder;
  private JdbcTemplate jdbc;
  private String login;
  private int usuario;

  @BeforeEach
  void preparar() {
    jdbc = new JdbcTemplate(ds);
    assertEquals(
        "pince_validacao_20261102", jdbc.queryForObject("SELECT current_database()", String.class));
    login = "config_" + UUID.randomUUID().toString().substring(0, 8);
    usuario = criarConta(login, "ADMINISTRADOR");
  }

  private int criarConta(String nome, String perfil) {
    return jdbc.queryForObject(
        """
        INSERT INTO usuario(nome, login, senha, ativo, nivel_acesso)
        VALUES ('Teste configuração', ?, ?, true, ?) RETURNING id
        """,
        Integer.class,
        nome,
        encoder.encode(SENHA),
        perfil);
  }

  private MockHttpSession entrar(String conta, String senha) throws Exception {
    var resultado =
        mvc.perform(post("/login").with(csrf()).param("username", conta).param("password", senha))
            .andExpect(redirectedUrl("/"))
            .andReturn();
    return (MockHttpSession) resultado.getRequest().getSession(false);
  }

  @Test
  void anonimoPrecisaDeLogin() throws Exception {
    mvc.perform(get("/configuracoes")).andExpect(status().is3xxRedirection());
    mvc.perform(get("/login")).andExpect(status().isOk());
  }

  @Test
  void preferenciasPersistemSemDuplicarEIgnoramIdEnviado() throws Exception {
    int outro = criarConta(login + "_outro", "OPERADOR");
    var sessao = entrar(login, SENHA);
    mvc.perform(get("/configuracoes").session(sessao))
        .andExpect(status().isOk())
        .andExpect(model().attribute("preferencias", new Preferencias("claro", "confortavel")));
    for (String tema : new String[] {"claro", "escuro"}) {
      mvc.perform(
              post("/configuracoes/preferencias")
                  .session(sessao)
                  .with(csrf())
                  .param("tema", tema)
                  .param("densidade", "compacta")
                  .param("id_usuario", Integer.toString(outro)))
          .andExpect(redirectedUrl("/configuracoes"));
    }
    assertEquals(
        1L,
        jdbc.queryForObject(
            "SELECT count(*) FROM preferencia_usuario WHERE id_usuario=?", Long.class, usuario));
    assertEquals(
        0L,
        jdbc.queryForObject(
            "SELECT count(*) FROM preferencia_usuario WHERE id_usuario=?", Long.class, outro));
    mvc.perform(post("/logout").session(sessao).with(csrf()))
        .andExpect(status().is3xxRedirection());
    mvc.perform(get("/configuracoes").session(entrar(login, SENHA)))
        .andExpect(status().isOk())
        .andExpect(model().attribute("preferencias", new Preferencias("escuro", "compacta")))
        .andExpect(content().string(org.hamcrest.Matchers.containsString("data-tema=\"escuro\"")))
        .andExpect(
            content().string(org.hamcrest.Matchers.containsString("data-densidade=\"compacta\"")));
    mvc.perform(get("/configuracoes").session(entrar(login + "_outro", SENHA)))
        .andExpect(model().attribute("preferencias", new Preferencias("claro", "confortavel")));
  }

  @Test
  void preferenciasInvalidasSaoRecusadas() throws Exception {
    mvc.perform(
            post("/configuracoes/preferencias")
                .session(entrar(login, SENHA))
                .with(csrf())
                .param("tema", "invalido")
                .param("densidade", "compacta"))
        .andExpect(status().isBadRequest());
  }

  @Test
  void postSemCsrfNaoGrava() throws Exception {
    mvc.perform(
            post("/configuracoes/preferencias")
                .session(entrar(login, SENHA))
                .param("tema", "escuro")
                .param("densidade", "compacta"))
        .andExpect(status().isForbidden());
    assertEquals(
        0L,
        jdbc.queryForObject(
            "SELECT count(*) FROM preferencia_usuario WHERE id_usuario=?", Long.class, usuario));
  }

  @Test
  void administradorAlteraOrganizacao() throws Exception {
    var sessao = entrar(login, SENHA);
    mvc.perform(
            post("/configuracoes/organizacao")
                .session(sessao)
                .with(csrf())
                .param("nome", "Organização de teste"))
        .andExpect(redirectedUrl("/configuracoes"));
    mvc.perform(get("/configuracoes").session(sessao))
        .andExpect(model().attribute("nomeOrganizacao", "Organização de teste"));
    assertEquals(
        "Organização de teste",
        jdbc.queryForObject(
            "SELECT nome_organizacao FROM configuracao_sistema WHERE id=1", String.class));
  }

  @ParameterizedTest
  @ValueSource(strings = {"OPERADOR", "GESTOR"})
  void perfilNaoAdministrativoNaoAlteraOrganizacao(String perfil) throws Exception {
    jdbc.update("UPDATE usuario SET nivel_acesso=? WHERE id=?", perfil, usuario);
    mvc.perform(
            post("/configuracoes/organizacao")
                .session(entrar(login, SENHA))
                .with(csrf())
                .param("nome", "Alteração proibida"))
        .andExpect(status().isForbidden());
  }

  @Test
  void trocaDeSenhaEncerraSessaoImediatamente() throws Exception {
    var sessao = entrar(login, SENHA);
    String nova = "SenhaNovaConfiguracao!2026";
    mvc.perform(
            post("/senha")
                .session(sessao)
                .with(csrf())
                .param("atual", SENHA)
                .param("nova", nova)
                .param("confirmar", nova))
        .andExpect(redirectedUrl("/login?alterada"));
    assertTrue(sessao.isInvalid());
    mvc.perform(get("/configuracoes")).andExpect(status().is3xxRedirection());
    mvc.perform(post("/login").with(csrf()).param("username", login).param("password", SENHA))
        .andExpect(redirectedUrl("/login?error"));
    mvc.perform(get("/configuracoes").session(entrar(login, nova))).andExpect(status().isOk());
  }

  @ParameterizedTest
  @ValueSource(strings = {"ADMINISTRADOR", "OPERADOR"})
  void administradorTemAcessoCompletoEFuncionarioTemAcessoRestrito(String perfil) throws Exception {
    jdbc.update("UPDATE usuario SET nivel_acesso=? WHERE id=?", perfil, usuario);
    var sessao = entrar(login, SENHA);
    for (String rota :
        new String[] {
          "/",
          "/consultas",
          "/disponibilidade",
          "/historico",
          "/estoque",
          "/cadastros/produto",
          "/cadastros/fornecedor",
          "/configuracoes",
          "/senha"
        }) {
      mvc.perform(get(rota).session(sessao)).andExpect(status().isOk());
    }
    int statusEsperado = perfil.equals("ADMINISTRADOR") ? 200 : 403;
    for (String rota :
        new String[] {
          "/usuarios",
          "/pedidos",
          "/relatorios",
          "/custos-iniciais",
          "/cadastros/categoria",
          "/cadastros/setor"
        }) {
      mvc.perform(get(rota).session(sessao)).andExpect(status().is(statusEsperado));
    }
  }

  @Test
  void funcionarioNaoSePromoveNemCriaUsuarios() throws Exception {
    jdbc.update("UPDATE usuario SET nivel_acesso='OPERADOR' WHERE id=?", usuario);
    var sessao = entrar(login, SENHA);
    mvc.perform(
            post("/usuarios")
                .session(sessao)
                .with(csrf())
                .param("id", Integer.toString(usuario))
                .param("nome", "Tentativa")
                .param("login", login)
                .param("perfil", "ADMINISTRADOR")
                .param("ativo", "true"))
        .andExpect(status().isForbidden());
  }

  @Test
  void loginRecusaCsrfAusenteSenhaErradaEContaInativa() throws Exception {
    mvc.perform(post("/login").param("username", login).param("password", SENHA))
        .andExpect(status().isForbidden());
    mvc.perform(post("/login").with(csrf()).param("username", login).param("password", "incorreta"))
        .andExpect(redirectedUrl("/login?error"));
    jdbc.update("UPDATE usuario SET ativo=false WHERE id=?", usuario);
    mvc.perform(post("/login").with(csrf()).param("username", login).param("password", SENHA))
        .andExpect(redirectedUrl("/login?error"));
  }

  @Test
  void loginRenovaIdentificadorDaSessao() throws Exception {
    var sessao = new MockHttpSession();
    String anterior = sessao.getId();
    mvc.perform(
            post("/login")
                .session(sessao)
                .with(
                    request -> {
                      request.setRequestedSessionId(anterior);
                      request.setRequestedSessionIdValid(true);
                      return request;
                    })
                .with(csrf())
                .param("username", login)
                .param("password", SENHA))
        .andExpect(redirectedUrl("/"));
    assertNotEquals(anterior, sessao.getId());
  }

  @Test
  void rebaixamentoDePerfilValeNaSessaoJaAberta() throws Exception {
    var sessao = entrar(login, SENHA);
    mvc.perform(get("/usuarios").session(sessao)).andExpect(status().isOk());
    jdbc.update("UPDATE usuario SET nivel_acesso='OPERADOR' WHERE id=?", usuario);
    mvc.perform(get("/usuarios").session(sessao)).andExpect(status().isForbidden());
    mvc.perform(get("/pedidos").session(sessao)).andExpect(status().isForbidden());
    mvc.perform(get("/estoque").session(sessao)).andExpect(status().isOk());
  }

  @Test
  void trocaDeSenhaInvalidaTambemOutraSessao() throws Exception {
    var primeira = entrar(login, SENHA);
    var segunda = entrar(login, SENHA);
    String nova = "SenhaNovaOutraSessao!2026";
    mvc.perform(
            post("/senha")
                .session(primeira)
                .with(csrf())
                .param("atual", SENHA)
                .param("nova", nova)
                .param("confirmar", nova))
        .andExpect(redirectedUrl("/login?alterada"));
    mvc.perform(get("/estoque").session(segunda)).andExpect(redirectedUrl("/login?expired"));
    assertTrue(segunda.isInvalid());
  }

  @Test
  void senhaAtualIncorretaNaoAlteraHash() throws Exception {
    String hash =
        jdbc.queryForObject("SELECT senha FROM usuario WHERE id=?", String.class, usuario);
    mvc.perform(
            post("/senha")
                .session(entrar(login, SENHA))
                .with(csrf())
                .param("atual", "incorreta")
                .param("nova", "SenhaNovaValida!2026")
                .param("confirmar", "SenhaNovaValida!2026"))
        .andExpect(status().isBadRequest());
    assertEquals(
        hash, jdbc.queryForObject("SELECT senha FROM usuario WHERE id=?", String.class, usuario));
  }

  @Test
  void funcionarioNaoExecutaPostsAdministrativosDiretos() throws Exception {
    jdbc.update("UPDATE usuario SET nivel_acesso='OPERADOR' WHERE id=?", usuario);
    var sessao = entrar(login, SENHA);
    mvc.perform(
            post("/pedidos")
                .session(sessao)
                .with(csrf())
                .param("fornecedor", "1")
                .param("produto", "1")
                .param("quantidade", "1")
                .param("preco", "1"))
        .andExpect(status().isForbidden());
    mvc.perform(
            post("/custos-iniciais")
                .session(sessao)
                .with(csrf())
                .param("lote", "1")
                .param("custo", "1"))
        .andExpect(status().isForbidden());
    mvc.perform(
            post("/cadastros/categoria")
                .session(sessao)
                .with(csrf())
                .param("nome", "Não autorizado"))
        .andExpect(status().isForbidden());
    mvc.perform(get("/relatorios/csv").param("codigo", "estoque-minimo").session(sessao))
        .andExpect(status().isForbidden());
  }

  @Test
  void templatesDeCadastrosRenderizamParaAdministrador() throws Exception {
    var sessao = entrar(login, SENHA);
    for (var tipo : br.edu.unoesc.pince.cadastro.TipoCadastro.values()) {
      mvc.perform(get("/cadastros/" + tipo.getTabela()).session(sessao)).andExpect(status().isOk());
      mvc.perform(get("/cadastros/" + tipo.getTabela() + "/formulario").session(sessao))
          .andExpect(status().isOk());
    }
    mvc.perform(get("/vinculos").session(sessao)).andExpect(status().isOk());
    mvc.perform(get("/cadastros").session(sessao)).andExpect(status().isOk());
    mvc.perform(get("/").session(sessao))
        .andExpect(content().string(org.hamcrest.Matchers.containsString("Buscar produto")))
        .andExpect(content().string(org.hamcrest.Matchers.containsString("<title>Início |")));
  }
}
