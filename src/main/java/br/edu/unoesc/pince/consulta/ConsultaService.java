package br.edu.unoesc.pince.consulta;

import br.edu.unoesc.pince.Pagina;
import br.edu.unoesc.pince.consulta.ResultadosConsulta.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import org.springframework.stereotype.Service;

/**
 * Casos de uso de consulta da tela inicial: produtos, fornecedores, categorias e movimentações.
 *
 * <p>Valida e normaliza os parâmetros recebidos da interface antes de delegar a leitura ao
 * {@link ConsultaRepository}.
 */
@Service
public class ConsultaService {
  /** Quantidade de registros exibidos por página nas consultas. */
  public static final int TAMANHO_PAGINA = 20;
  private final ConsultaRepository repository;

  /**
   * @param repository acesso de leitura ao banco
   */
  public ConsultaService(ConsultaRepository repository) {
    this.repository = repository;
  }

  /**
   * @return nome do banco ao qual a aplicação está conectada
   */
  public String nomeBanco() {
    return repository.nomeBanco();
  }

  /**
   * Consulta produtos por nome ou código de barras.
   *
   * @param busca texto procurado (até 100 caracteres); vazio retorna todos
   * @param baixo se verdadeiro, retorna somente produtos abaixo do estoque mínimo
   * @param pagina número da página (valores menores que 1 viram 1)
   * @return página de produtos
   */
  public Pagina<Produto> consultarProdutos(String busca, boolean baixo, long pagina) {
    return repository.produtos(normalizarBusca(busca), baixo, Math.max(1, pagina), TAMANHO_PAGINA);
  }

  /**
   * Consulta fornecedores por nome ou CNPJ.
   *
   * @param busca texto procurado (até 100 caracteres); vazio retorna todos
   * @param pagina número da página
   * @return página de fornecedores
   */
  public Pagina<Fornecedor> consultarFornecedores(String busca, long pagina) {
    return repository.fornecedores(normalizarBusca(busca), Math.max(1, pagina), TAMANHO_PAGINA);
  }

  /**
   * @param pagina número da página
   * @return página de categorias
   */
  public Pagina<Categoria> consultarCategorias(long pagina) {
    return repository.categorias(Math.max(1, pagina), TAMANHO_PAGINA);
  }

  /**
   * Consulta o histórico de movimentações com filtros opcionais.
   *
   * @param tipo vazio (todas), {@code E} (entrada) ou {@code S} (saída)
   * @param inicio data inicial no formato {@code aaaa-mm-dd}, ou vazio
   * @param fim data final inclusiva no formato {@code aaaa-mm-dd}, ou vazio
   * @param pagina número da página
   * @return página de movimentações, da mais recente para a mais antiga
   * @throws IllegalArgumentException se o tipo, as datas ou o período forem inválidos
   */
  public Pagina<Movimentacao> consultarMovimentacoes(
      String tipo, String inicio, String fim, long pagina) {
    tipo = tipo == null ? "" : tipo.trim();
    if (!tipo.isEmpty() && !tipo.equals("E") && !tipo.equals("S")) {
      throw new IllegalArgumentException("Selecione todos os tipos, entrada ou saída.");
    }
    LocalDate de = lerData(inicio);
    LocalDate ate = lerData(fim);
    validarPeriodo(de, ate);
    return repository.movimentacoes(tipo, de, ate, Math.max(1, pagina), TAMANHO_PAGINA);
  }

  /**
   * Garante que a data inicial não seja posterior à final.
   *
   * @param inicio data inicial, ou {@code null}
   * @param fim data final, ou {@code null}
   * @throws IllegalArgumentException se o período estiver invertido
   */
  public void validarPeriodo(LocalDate inicio, LocalDate fim) {
    if (inicio != null && fim != null && inicio.isAfter(fim)) {
      throw new IllegalArgumentException("A data inicial não pode ser posterior à data final.");
    }
  }

  /** Converte texto {@code aaaa-mm-dd} em data; texto vazio resulta em {@code null}. */
  private LocalDate lerData(String texto) {
    if (texto == null || texto.isBlank()) return null;
    try {
      LocalDate data = LocalDate.parse(texto.trim());
      if (data.getYear() < 1 || data.getYear() > 9999) {
        throw new IllegalArgumentException("Informe datas entre os anos 0001 e 9999.");
      }
      return data;
    } catch (DateTimeParseException exception) {
      throw new IllegalArgumentException("Informe datas válidas no formato ano-mês-dia.");
    }
  }

  /** Remove espaços das pontas e limita o termo a 100 caracteres. */
  private String normalizarBusca(String texto) {
    String busca = texto == null ? "" : texto.trim();
    if (busca.length() > 100)
      throw new IllegalArgumentException("A busca deve ter no máximo 100 caracteres.");
    return busca;
  }
}
