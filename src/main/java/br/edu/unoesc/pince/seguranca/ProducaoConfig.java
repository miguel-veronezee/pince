package br.edu.unoesc.pince.seguranca;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;

/** Impede combinação de perfil público com autenticação automática local. */
@Configuration
@Profile("producao")
public class ProducaoConfig {
  /**
   * @param ambiente perfis ativos do Spring
   * @throws IllegalStateException se o perfil {@code demonstracao} estiver ativo junto com {@code producao}
   */
  public ProducaoConfig(Environment ambiente) {
    if (ambiente.acceptsProfiles(Profiles.of("demonstracao"))) {
      throw new IllegalStateException("Produção não pode usar o perfil demonstracao.");
    }
  }
}
