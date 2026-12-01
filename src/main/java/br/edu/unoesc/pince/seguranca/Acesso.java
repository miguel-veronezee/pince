package br.edu.unoesc.pince.seguranca;

import java.util.Arrays;
import javax.sql.DataSource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

/** Confere a conta e o perfil atuais no banco antes de autorizar uma operação. */
@Service
public class Acesso {
  private final JdbcTemplate jdbc;

  /**
   * @param ds conexão usada para conferir se a conta continua ativa
   */
  public Acesso(DataSource ds) {
    jdbc = new JdbcTemplate(ds);
  }

  /**
   * Dados necessários à autorização e à identificação do responsável pelas operações.
   *
   * @param id identificador da conta
   * @param nome nome de apresentação
   * @param login identificador de autenticação
   * @param perfil nível de acesso em maiúsculas
   */
  public record UsuarioAtual(int id, String nome, String login, String perfil) {}

  /**
   * Reconsulta a conta para aplicar desativação e mudança de perfil a sessões existentes.
   *
   * @return usuário autenticado e ativo
   * @throws AccessDeniedException se não houver autenticação ou a conta não estiver ativa
   */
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

  /**
   * Exige um dos perfis informados; administradores podem executar todas as operações.
   *
   * @param perfis níveis autorizados, como OPERADOR ou GESTOR
   * @return usuário autorizado, também usado como autor da operação
   * @throws AccessDeniedException se a conta não estiver ativa ou seu perfil não for permitido
   */
  public UsuarioAtual exigir(String... perfis) {
    var usuario = atual();
    if (!usuario.perfil().equals("ADMINISTRADOR")
        && !Arrays.asList(perfis).contains(usuario.perfil()))
      throw new AccessDeniedException("Seu perfil não permite esta operação.");
    return usuario;
  }
}
