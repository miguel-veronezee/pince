package br.edu.unoesc.pince;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Ponto de entrada do PINCE (Plataforma Integrada de Controle de Estoque).
 *
 * <p>Inicializa o contexto do Spring Boot, que carrega os controladores web, os serviços de
 * negócio, a segurança e as migrações do banco de dados.
 */
@SpringBootApplication
public class PinceApplication {

  /**
   * Inicia a aplicação web.
   *
   * @param args argumentos de linha de comando repassados ao Spring Boot
   */
  public static void main(String[] args) {
    SpringApplication.run(PinceApplication.class, args);
  }
}
