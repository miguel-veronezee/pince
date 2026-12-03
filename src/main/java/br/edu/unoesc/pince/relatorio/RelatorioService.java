package br.edu.unoesc.pince.relatorio;

import br.edu.unoesc.pince.Pagina;
import br.edu.unoesc.pince.dominio.Decimal;
import br.edu.unoesc.pince.dominio.RegraNegocioException;
import br.edu.unoesc.pince.seguranca.Acesso;
import java.nio.charset.StandardCharsets;
import java.util.*;
import javax.sql.DataSource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Executa as especializações de Relatorio pelo contrato comum e prepara páginas ou CSV. */
@Service
public class RelatorioService {
  private final List<Relatorio> relatorios;
  private final JdbcTemplate jdbc;
  private final Acesso acesso;

  /**
   * Recebe os relatórios registrados e limita cada consulta a dez segundos.
   *
   * @param relatorios especializações disponíveis no contexto Spring
   * @param ds conexão de persistência
   * @param acesso verificação do usuário e de suas permissões
   */
  public RelatorioService(List<Relatorio> relatorios, DataSource ds, Acesso acesso) {
    this.relatorios = List.copyOf(relatorios);
    jdbc = new JdbcTemplate(ds);
    jdbc.setQueryTimeout(10);
    this.acesso = acesso;
  }

  /**
   * @return tipos disponíveis para um gestor ou administrador autenticado
   */
  public List<Relatorio> tipos() {
    acesso.exigir("GESTOR");
    return relatorios;
  }

  /**
   * Localiza um relatório após conferir a permissão gerencial.
   *
   * @param codigo identificador do tipo de relatório
   * @return especialização que prepara a consulta
   * @throws RegraNegocioException se o código não estiver registrado
   */
  public Relatorio encontrar(String codigo) {
    acesso.exigir("GESTOR");
    return relatorios.stream()
        .filter(r -> r.getCodigo().equals(codigo))
        .findFirst()
        .orElseThrow(() -> new RegraNegocioException("Relatório desconhecido."));
  }

  /**
   * @return produtos para o filtro dos relatórios, em ordem alfabética
   */
  public List<Map<String, Object>> produtos() {
    acesso.exigir("GESTOR");
    return jdbc.queryForList("SELECT id,nome FROM public.produto ORDER BY nome,id");
  }

  /**
   * @return setores para o filtro dos relatórios, em ordem alfabética
   */
  public List<Map<String, Object>> setores() {
    acesso.exigir("GESTOR");
    return jdbc.queryForList("SELECT id,nome FROM public.setor ORDER BY nome,id");
  }

  private static final java.text.DecimalFormatSymbols BR =
      java.text.DecimalFormatSymbols.getInstance(Locale.of("pt", "BR"));

  /** Números decimais saem no padrão brasileiro, na tela e no CSV (Excel em português). */
  static String formatar(Decimal valor, int escala) {
    var formato = new java.text.DecimalFormat(escala == 2 ? "#,##0.00" : "#,##0.###", BR);
    formato.setRoundingMode(java.math.RoundingMode.HALF_UP);
    return valor.formatar(formato);
  }

  private List<List<String>> executar(
      Relatorio relatorio, Relatorio.ConsultaRelatorio consulta, int limite, long offset) {
    var args = new ArrayList<>(consulta.parametros());
    args.add(limite);
    args.add(offset);
    return jdbc.query(
        consulta.sql() + " LIMIT ? OFFSET ?",
        (rs, n) -> {
          var linha = new ArrayList<String>();
          var meta = rs.getMetaData();
          for (int i = 1; i <= relatorio.getColunas().size(); i++) {
            int tipo = meta.getColumnType(i);
            if (tipo == java.sql.Types.NUMERIC || tipo == java.sql.Types.DECIMAL) {
              var numero = Decimal.de(rs.getString(i));
              linha.add(numero == null ? "" : formatar(numero, numero.scale()));
            } else {
              String valor = rs.getString(i);
              linha.add(valor == null ? "" : valor);
            }
          }
          return linha;
        },
        args.toArray());
  }

  /**
   * Consulta total e linhas na mesma visão transacional, em páginas de vinte registros.
   *
   * @param codigo identificador do relatório
   * @param filtro critérios aplicáveis à consulta
   * @param numero página solicitada, ajustada ao intervalo disponível
   * @return página de valores na ordem dos cabeçalhos
   */
  @Transactional(
      readOnly = true,
      isolation = org.springframework.transaction.annotation.Isolation.REPEATABLE_READ)
  public Pagina<List<String>> gerar(String codigo, FiltroRelatorio filtro, long numero) {
    var r = encontrar(codigo);
    var consulta = r.preparar(filtro);
    long total =
        jdbc.queryForObject(
            "SELECT count(*) FROM (" + consulta.sql() + ") resultado",
            Long.class,
            consulta.parametros().toArray());
    long atual = Math.min(Math.max(1, numero), Math.max(1, (total + 19) / 20));
    return new Pagina<>(executar(r, consulta, 20, (atual - 1) * 20), atual, 20, total);
  }

  /**
   * Exporta todos os resultados filtrados em UTF-8, com BOM, cabeçalho e separador ponto e vírgula.
   *
   * @param codigo identificador do relatório
   * @param filtro mesmos critérios aceitos pela consulta em tela
   * @return conteúdo do arquivo CSV
   * @throws RegraNegocioException se houver mais de dez mil linhas ou o tipo for desconhecido
   */
  @Transactional(readOnly = true)
  public byte[] exportar(String codigo, FiltroRelatorio filtro) {
    var r = encontrar(codigo);
    var linhas = executar(r, r.preparar(filtro), 10001, 0);
    if (linhas.size() > 10000)
      throw new RegraNegocioException(
          "A exportação permite até 10.000 linhas. Restrinja o período ou produto.");
    var resultado = new ResultadoRelatorio(r.getTitulo(), r.getColunas(), linhas);
    StringBuilder csv = new StringBuilder("\uFEFF");
    csv.append(linhaCsv(resultado.colunas()));
    for (var linha : resultado.linhas()) csv.append(linhaCsv(linha));
    return csv.toString().getBytes(StandardCharsets.UTF_8);
  }

  /**
   * Escapa aspas e protege células com prefixos interpretados como fórmulas em planilhas.
   *
   * @param valores células de uma linha, admitindo valores nulos
   * @return linha CSV terminada em CRLF, com todas as células entre aspas
   */
  public static String linhaCsv(List<String> valores) {
    return String.join(";", valores.stream().map(RelatorioService::celulaCsv).toList()) + "\r\n";
  }

  private static String celulaCsv(String valor) {
    String texto = valor == null ? "" : valor;
    String inicio = texto.stripLeading();
    if (!inicio.isEmpty() && "=+-@".indexOf(inicio.charAt(0)) >= 0
        || texto.startsWith("\t")
        || texto.startsWith("\r")
        || texto.startsWith("\n")) texto = "'" + texto;
    return "\"" + texto.replace("\"", "\"\"") + "\"";
  }
}
