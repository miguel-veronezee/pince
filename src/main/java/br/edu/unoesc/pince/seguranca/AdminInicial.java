package br.edu.unoesc.pince.seguranca;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

/** Provisionamento explicito por variaveis de ambiente; nao existe senha padrao. */
@Component
public class AdminInicial implements ApplicationRunner {
  private final Environment env;
  private final UsuarioService usuarios;

  public AdminInicial(Environment env, UsuarioService usuarios) {
    this.env = env;
    this.usuarios = usuarios;
  }

  @Override
  public void run(ApplicationArguments args) {
    String login = env.getProperty("PINCE_ADMIN_LOGIN"),
        senha = env.getProperty("PINCE_ADMIN_SENHA");
    if (login != null && senha != null) usuarios.criarAdministradorInicial(login, senha);
  }
}
