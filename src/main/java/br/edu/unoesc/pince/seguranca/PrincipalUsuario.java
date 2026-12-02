package br.edu.unoesc.pince.seguranca;

import java.util.Collection;
import java.util.List;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

/**
 * Usuário autenticado na sessão do Spring Security; nunca é enviado como modelo para o template.
 *
 * @param login identificador de acesso
 * @param hash hash BCrypt da senha
 * @param ativo se a conta está ativa
 * @param perfil {@code ADMINISTRADOR}, {@code OPERADOR} ou {@code GESTOR}
 */
public record PrincipalUsuario(String login, String hash, boolean ativo, String perfil)
    implements UserDetails {
  @Override
  public String toString() {
    return login;
  }

  @Override
  public String getUsername() {
    return login;
  }

  @Override
  public String getPassword() {
    return hash;
  }

  @Override
  public boolean isEnabled() {
    return ativo;
  }

  @Override
  public Collection<? extends GrantedAuthority> getAuthorities() {
    return List.of(new SimpleGrantedAuthority("ROLE_" + perfil));
  }
}
