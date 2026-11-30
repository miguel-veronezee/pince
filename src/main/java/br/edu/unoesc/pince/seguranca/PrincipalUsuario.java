package br.edu.unoesc.pince.seguranca;

import java.util.Collection;
import java.util.List;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

/** Principal apenas da sessao; nunca e enviado como modelo para o template. */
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
