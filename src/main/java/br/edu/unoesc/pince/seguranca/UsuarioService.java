package br.edu.unoesc.pince.seguranca;

import br.edu.unoesc.pince.dominio.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import javax.sql.DataSource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UsuarioService {
  private final JdbcTemplate jdbc;
  private final Acesso acesso;
  private final PasswordEncoder encoder;

  public UsuarioService(DataSource ds, Acesso acesso, PasswordEncoder encoder) {
    jdbc = new JdbcTemplate(ds);
    this.acesso = acesso;
    this.encoder = encoder;
  }

  public List<Map<String, Object>> listar() {
    acesso.exigir("ADMINISTRADOR");
    return jdbc.queryForList("SELECT id,nome,login,ativo,nivel_acesso FROM usuario ORDER BY id");
  }

  public static void validarSenha(String senha) {
    if (senha == null || senha.length() < 10 || senha.getBytes(StandardCharsets.UTF_8).length > 72)
      throw new RegraNegocioException(
          "A senha deve ter no mínimo 10 caracteres e no máximo 72 bytes UTF-8.");
  }

  private String login(String texto) {
    String login = Validacao.texto(texto, "Login", 60).toLowerCase(Locale.ROOT);
    if (!login.matches("[a-z0-9._-]+"))
      throw new RegraNegocioException(
          "Login deve conter letras sem acento, números, ponto, hífen ou sublinhado.");
    return login;
  }

  @Transactional
  public void salvar(
      Integer id, String nome, String login, String perfil, boolean ativo, String senha) {
    acesso.exigir("ADMINISTRADOR");
    jdbc.execute("SELECT pg_advisory_xact_lock(709203)");
    nome = Validacao.texto(nome, "Nome", 60);
    login = login(login);
    if (!Set.of("ADMINISTRADOR", "OPERADOR", "GESTOR").contains(perfil))
      throw new RegraNegocioException("Perfil inválido.");
    if (id == null) {
      validarSenha(senha);
      jdbc.update(
          "INSERT INTO usuario(nome,login,nivel_acesso,ativo,senha) VALUES(?,?,?,?,?)",
          nome,
          login,
          perfil,
          ativo,
          encoder.encode(senha));
    } else {
      var anterior =
          jdbc.queryForList(
              "SELECT ativo,upper(nivel_acesso) AS perfil,senha FROM usuario WHERE id=? FOR UPDATE",
              id);
      if (anterior.isEmpty()) throw new RegraNegocioException("Usuário não encontrado.");
      if (Boolean.TRUE.equals(anterior.getFirst().get("ativo"))
          && "ADMINISTRADOR".equals(anterior.getFirst().get("perfil"))
          && (!ativo || !perfil.equals("ADMINISTRADOR"))
          && jdbc.queryForObject(
                  "SELECT count(*) FROM usuario WHERE ativo AND"
                      + " upper(nivel_acesso)='ADMINISTRADOR'",
                  Long.class)
              <= 1) throw new RegraNegocioException("Mantenha pelo menos um administrador ativo.");
      String hash = anterior.getFirst().get("senha").toString();
      if (senha != null && !senha.isEmpty()) {
        validarSenha(senha);
        hash = encoder.encode(senha);
      }
      if (ativo && !hash.matches("\\$2[aby]\\$.*"))
        throw new RegraNegocioException("Defina uma nova senha para ativar esta conta antiga.");
      jdbc.update(
          "UPDATE usuario SET nome=?,login=?,nivel_acesso=?,ativo=?,senha=? WHERE id=?",
          nome,
          login,
          perfil,
          ativo,
          hash,
          id);
    }
  }

  @Transactional
  public void trocarSenha(String atual, String nova, String confirmar) {
    var usuario = acesso.atual();
    validarSenha(nova);
    if (!nova.equals(confirmar))
      throw new RegraNegocioException("A confirmação da senha não confere.");
    String hash =
        jdbc.queryForObject(
            "SELECT senha FROM usuario WHERE id=? FOR UPDATE", String.class, usuario.id());
    if (atual == null || !encoder.matches(atual, hash))
      throw new RegraNegocioException("Senha atual incorreta.");
    jdbc.update("UPDATE usuario SET senha=? WHERE id=?", encoder.encode(nova), usuario.id());
  }

  @Transactional
  public void criarAdministradorInicial(String login, String senha) {
    jdbc.execute("SELECT pg_advisory_xact_lock(709203)");
    if (jdbc.queryForObject(
            "SELECT count(*) FROM usuario WHERE ativo AND upper(nivel_acesso)='ADMINISTRADOR'",
            Long.class)
        > 0) return;
    validarSenha(senha);
    jdbc.update(
        "INSERT INTO usuario(nome,login,senha,ativo,nivel_acesso)"
            + " VALUES(?,?,?,true,'ADMINISTRADOR')",
        "Administrador inicial",
        login(login),
        encoder.encode(senha));
  }
}
