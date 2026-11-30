package br.edu.unoesc.pince.relatorio;

import br.edu.unoesc.pince.Pagina;
import br.edu.unoesc.pince.dominio.RegraNegocioException;
import br.edu.unoesc.pince.seguranca.Acesso;
import java.nio.charset.StandardCharsets;
import java.util.*;
import javax.sql.DataSource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RelatorioService {
  private final List<Relatorio> relatorios;
  private final JdbcTemplate jdbc;
  private final Acesso acesso;

  public RelatorioService(List<Relatorio> relatorios, DataSource ds, Acesso acesso) {
    this.relatorios = List.copyOf(relatorios);
    jdbc = new JdbcTemplate(ds);
    jdbc.setQueryTimeout(10);
    this.acesso = acesso;
  }

  public List<Relatorio> tipos() {
    acesso.exigir("GESTOR");
    return relatorios;
  }

  public Relatorio encontrar(String codigo) {
    acesso.exigir("GESTOR");
    return relatorios.stream()
        .filter(r -> r.getCodigo().equals(codigo))
        .findFirst()
        .orElseThrow(() -> new RegraNegocioException("Relatório desconhecido."));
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
          for (int i = 1; i <= relatorio.getColunas().size(); i++) {
            String valor = rs.getString(i);
            linha.add(valor == null ? "" : valor);
          }
          return linha;
        },
        args.toArray());
  }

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
