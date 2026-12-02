package br.edu.unoesc.pince.configuracao;

import br.edu.unoesc.pince.dominio.RegraNegocioException;
import br.edu.unoesc.pince.dominio.Validacao;
import br.edu.unoesc.pince.seguranca.Acesso;
import java.util.Set;
import javax.sql.DataSource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Lê e grava preferências pessoais e a identificação da organização. */
@Service
public class ConfiguracaoService {
  private final JdbcTemplate jdbc;
  private final Acesso acesso;

  /**
   * Preferências de aparência de um usuário.
   *
   * @param tema {@code claro} ou {@code escuro}
   * @param densidade {@code confortavel} ou {@code compacta}
   */
  public record Preferencias(String tema, String densidade) {}

  /**
   * @param ds fonte de dados
   * @param acesso verificador do perfil do usuário autenticado
   */
  public ConfiguracaoService(DataSource ds, Acesso acesso) {
    this.jdbc = new JdbcTemplate(ds);
    this.acesso = acesso;
  }

  /**
   * @return preferências da conta autenticada, ou os padrões se não gravadas
   */
  @Transactional(readOnly = true)
  public Preferencias pessoais() {
    int id = acesso.atual().id();
    var resultado =
        jdbc.query(
            """
            SELECT tema, densidade FROM public.preferencia_usuario
            WHERE id_usuario = ?
            """,
            (rs, n) -> new Preferencias(rs.getString("tema"), rs.getString("densidade")),
            id);
    return resultado.isEmpty() ? new Preferencias("claro", "confortavel") : resultado.getFirst();
  }

  /**
   * Grava apenas as preferências da conta autenticada.
   *
   * @param tema claro ou escuro
   * @param densidade confortavel ou compacta
   * @throws RegraNegocioException se os valores não forem permitidos
   */
  @Transactional
  public void salvarPessoais(String tema, String densidade) {
    int id = acesso.atual().id();
    if (tema == null
        || densidade == null
        || !Set.of("claro", "escuro").contains(tema)
        || !Set.of("confortavel", "compacta").contains(densidade)) {
      throw new RegraNegocioException("Preferências inválidas.");
    }
    jdbc.update(
        """
        INSERT INTO public.preferencia_usuario(id_usuario, tema, densidade)
        VALUES (?, ?, ?)
        ON CONFLICT (id_usuario) DO UPDATE
        SET tema = excluded.tema, densidade = excluded.densidade
        """,
        id,
        tema,
        densidade);
  }

  /**
   * @return nome da organização para páginas autenticadas
   */
  @Transactional(readOnly = true)
  public String organizacao() {
    acesso.atual();
    return jdbc.queryForObject(
        """
        SELECT nome_organizacao FROM public.configuracao_sistema WHERE id = 1
        """,
        String.class);
  }

  /**
   * Altera a identificação global da instalação.
   *
   * @param nome nome visível, de 1 a 80 caracteres após limpeza
   * @throws org.springframework.security.access.AccessDeniedException sem perfil administrador
   * @throws RegraNegocioException se o nome for inválido
   */
  @Transactional
  public void salvarOrganizacao(String nome) {
    acesso.exigir("ADMINISTRADOR");
    nome = Validacao.texto(nome, "Organização", 80);
    jdbc.update(
        """
        UPDATE public.configuracao_sistema SET nome_organizacao = ? WHERE id = 1
        """,
        nome);
  }
}
