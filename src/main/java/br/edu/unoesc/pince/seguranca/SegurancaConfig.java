package br.edu.unoesc.pince.seguranca;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.IOException;
import javax.sql.DataSource;
import org.springframework.context.annotation.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.intercept.AuthorizationFilter;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Configuração do Spring Security: codificador de senhas BCrypt, carga de usuários do banco e
 * cadeia de filtros com as regras de acesso por rota.
 */
@Configuration
public class SegurancaConfig {
  @Bean
  PasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder(12);
  }

  @Bean
  UserDetailsService usuarios(DataSource ds) {
    var jdbc = new JdbcTemplate(ds);
    return login -> {
      var lista =
          jdbc.query(
              "SELECT login,senha,ativo,upper(nivel_acesso) AS perfil FROM usuario WHERE login=?",
              (r, n) ->
                  new PrincipalUsuario(
                      r.getString("login"),
                      r.getString("senha"),
                      r.getBoolean("ativo"),
                      r.getString("perfil")),
              login);
      if (lista.isEmpty()) throw new UsernameNotFoundException("Credenciais inválidas.");
      return lista.getFirst();
    };
  }

  @Bean
  @Profile("!demonstracao")
  SecurityFilterChain filtros(HttpSecurity http, UserDetailsService usuarios) throws Exception {
    http.authorizeHttpRequests(
            a ->
                a.requestMatchers(
                        "/login", "/error", "/css/**", "/img/**", "/js/**", "/favicon.svg")
                    .permitAll()
                    .anyRequest()
                    .authenticated())
        .formLogin(f -> f.loginPage("/login").defaultSuccessUrl("/", true).permitAll())
        .logout(l -> l.logoutSuccessUrl("/login?logout"));
    // Revalida a conta a cada requisicao: desativacao, perfil e senha nao ficam presos na sessao
    // antiga.
    http.addFilterBefore(
        new OncePerRequestFilter() {
          @Override
          protected void doFilterInternal(
              HttpServletRequest req, HttpServletResponse res, FilterChain chain)
              throws ServletException, IOException {
            var auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth != null && auth.getPrincipal() instanceof UserDetails anterior) {
              try {
                var atual = usuarios.loadUserByUsername(anterior.getUsername());
                if (!atual.isEnabled() || !atual.getPassword().equals(anterior.getPassword())) {
                  SecurityContextHolder.clearContext();
                  if (req.getSession(false) != null) req.getSession(false).invalidate();
                  res.sendRedirect("/login?expired");
                  return;
                }
                SecurityContextHolder.getContext()
                    .setAuthentication(
                        new UsernamePasswordAuthenticationToken(
                            atual, null, atual.getAuthorities()));
              } catch (UsernameNotFoundException ex) {
                SecurityContextHolder.clearContext();
                if (req.getSession(false) != null) req.getSession(false).invalidate();
                res.sendRedirect("/login?expired");
                return;
              }
            }
            chain.doFilter(req, res);
          }
        },
        AuthorizationFilter.class);
    return http.build();
  }
}
