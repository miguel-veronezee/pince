package br.edu.unoesc.pince.seguranca;

import java.util.Arrays;
import javax.sql.DataSource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class Acesso {
  private final JdbcTemplate jdbc;

  public Acesso(DataSource ds) {
    jdbc = new JdbcTemplate(ds);
  }

  public record UsuarioAtual(int id, String nome, String login, String perfil) {}

  public UsuarioAtual atual() {
    var auth = SecurityContextHolder.getContext().getAuthentication();
    if (auth == null || !auth.isAuthenticated())
      throw new AccessDeniedException("Autenticação necessária.");
    var usuarios =
        jdbc.query(
            "SELECT id,nome,login,upper(nivel_acesso) AS perfil FROM usuario WHERE login=? AND"
                + " ativo",
            (r, n) ->
                new UsuarioAtual(
                    r.getInt("id"),
                    r.getString("nome"),
                    r.getString("login"),
                    r.getString("perfil")),
            auth.getName());
    if (usuarios.isEmpty()) throw new AccessDeniedException("Conta inativa ou inexistente.");
    return usuarios.getFirst();
  }

  public UsuarioAtual exigir(String... perfis) {
    var usuario = atual();
    if (!usuario.perfil().equals("ADMINISTRADOR")
        && !Arrays.asList(perfis).contains(usuario.perfil()))
      throw new AccessDeniedException("Seu perfil não permite esta operação.");
    return usuario;
  }
}
