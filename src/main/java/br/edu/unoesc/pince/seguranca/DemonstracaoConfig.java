package br.edu.unoesc.pince.seguranca;

import java.util.UUID;
import javax.sql.DataSource;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.intercept.AuthorizationFilter;
import org.springframework.web.filter.OncePerRequestFilter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/** Acesso local sem login, preservando o responsável das operações e a proteção CSRF. */
@Configuration
@Profile("demonstracao")
public class DemonstracaoConfig {
    private static final String LOGIN = "demonstracao.local";

    @Bean
    ApplicationRunner prepararDemonstracao(DataSource ds, PasswordEncoder encoder) {
        return args -> {
            var jdbc = new JdbcTemplate(ds);
            jdbc.update("""
                    INSERT INTO usuario(nome,login,senha,ativo,nivel_acesso)
                    VALUES('Demonstração local',?,?,true,'ADMINISTRADOR')
                    ON CONFLICT(login) DO NOTHING
                    """, LOGIN, encoder.encode(UUID.randomUUID().toString()));
            boolean pronto = Boolean.TRUE.equals(jdbc.queryForObject("""
                    SELECT ativo AND nivel_acesso='ADMINISTRADOR' AND nome='Demonstração local'
                    FROM usuario WHERE login=?
                    """, Boolean.class, LOGIN));
            if (!pronto) throw new IllegalStateException("A conta de demonstração está indisponível.");
        };
    }

    @Bean
    SecurityFilterChain filtrosDemonstracao(HttpSecurity http, UserDetailsService usuarios) throws Exception {
        http.authorizeHttpRequests(a -> a.requestMatchers("/usuarios", "/senha").denyAll()
                .anyRequest().authenticated());
        http.addFilterBefore(new OncePerRequestFilter() {
            @Override
            protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
                    throws ServletException, IOException {
                if (req.getRequestURI().equals("/login") || req.getRequestURI().equals("/logout")) {
                    res.sendRedirect("/");
                    return;
                }
                var usuario = usuarios.loadUserByUsername(LOGIN);
                if (!usuario.isEnabled()) {
                    res.sendError(HttpServletResponse.SC_FORBIDDEN, "Demonstração indisponível.");
                    return;
                }
                var contexto = SecurityContextHolder.createEmptyContext();
                contexto.setAuthentication(new UsernamePasswordAuthenticationToken(
                        usuario, null, usuario.getAuthorities()));
                SecurityContextHolder.setContext(contexto);
                try {
                    chain.doFilter(req, res);
                } finally {
                    SecurityContextHolder.clearContext();
                }
            }
        }, AuthorizationFilter.class);
        return http.build();
    }
}
