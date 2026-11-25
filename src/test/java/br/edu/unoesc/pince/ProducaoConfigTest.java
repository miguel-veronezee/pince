package br.edu.unoesc.pince;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.edu.unoesc.pince.seguranca.ProducaoConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.BeanCreationException;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

/** Verifica que a configuração pública nunca admite autenticação automática. */
class ProducaoConfigTest {
    @Test
    void producaoIsoladaInicializa() {
        try (var contexto = new AnnotationConfigApplicationContext()) {
            contexto.getEnvironment().setActiveProfiles("producao");
            contexto.register(ProducaoConfig.class);
            assertDoesNotThrow(contexto::refresh);
        }
    }

    @Test
    void producaoComDemonstracaoInterrompeInicializacao() {
        try (var contexto = new AnnotationConfigApplicationContext()) {
            contexto.getEnvironment().setActiveProfiles("producao", "demonstracao");
            contexto.register(ProducaoConfig.class);
            var erro = assertThrows(BeanCreationException.class, contexto::refresh);
            assertTrue(erro.getMostSpecificCause().getMessage()
                    .contains("Produção não pode usar o perfil demonstracao"));
        }
    }
}
