package br.edu.unoesc.pince.web;

import br.edu.unoesc.pince.dominio.Decimal;
import br.edu.unoesc.pince.dominio.RegraNegocioException;
import br.edu.unoesc.pince.dominio.Validacao;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.beans.PropertyEditorSupport;
import java.net.URI;
import java.sql.SQLException;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.support.RequestContextUtils;

/**
 * Converte falhas em mensagens legíveis. Em envios de formulário feitos pela própria aplicação, o
 * usuário volta à página de origem com a mensagem e os campos preenchidos; nas demais requisições é
 * exibida a página de erro.
 */
@ControllerAdvice
public class TratamentoErros {
  /** Campos que nunca voltam ao navegador. */
  private static final Set<String> CAMPOS_OMITIDOS =
      Set.of("_csrf", "senha", "atual", "nova", "confirmar");

  private static final Pattern CHAVE_DUPLICADA = Pattern.compile("Key \\((.+?)\\)=");

  private static final Map<String, String> ROTULOS =
      Map.ofEntries(
          Map.entry("nome", "nome"),
          Map.entry("sigla", "sigla"),
          Map.entry("cnpj", "CNPJ"),
          Map.entry("codigo_barras", "código de barras"),
          Map.entry("numero_lote", "número do lote"),
          Map.entry("login", "login"),
          Map.entry("email", "e-mail"),
          Map.entry("codigo_cep", "CEP"),
          Map.entry("centro_custo", "centro de custo"));

  /**
   * Aceita vírgula decimal em todos os parâmetros numéricos dos controladores.
   *
   * @param binder vinculador de dados da requisição
   */
  @InitBinder
  public void numeros(WebDataBinder binder) {
    binder.registerCustomEditor(
        Decimal.class,
        new PropertyEditorSupport() {
          @Override
          public void setAsText(String texto) {
            setValue(Validacao.numero(texto, "O valor informado"));
          }
        });
  }

  /**
   * Trata violações de regra de negócio e argumentos inválidos (HTTP 400).
   *
   * @param ex falha ocorrida
   * @param req requisição atual
   * @param res resposta atual
   * @param model modelo da página de erro
   * @return template ou redirecionamento com a mensagem
   */
  @ExceptionHandler({RegraNegocioException.class, IllegalArgumentException.class})
  public String regra(
      RuntimeException ex, HttpServletRequest req, HttpServletResponse res, Model model) {
    return responder(ex.getMessage(), HttpStatus.BAD_REQUEST, req, res, model);
  }

  /**
   * Trata falhas do banco, traduzindo restrições violadas em mensagens legíveis (HTTP 409).
   *
   * @param ex falha ocorrida
   * @param req requisição atual
   * @param res resposta atual
   * @param model modelo da página de erro
   * @return template ou redirecionamento com a mensagem
   */
  @ExceptionHandler(DataAccessException.class)
  public String banco(
      DataAccessException ex, HttpServletRequest req, HttpServletResponse res, Model model) {
    return responder(mensagemBanco(ex), HttpStatus.CONFLICT, req, res, model);
  }

  /**
   * Trata parâmetros com tipo ou formato inválido (HTTP 400).
   *
   * @param ex falha ocorrida
   * @param req requisição atual
   * @param res resposta atual
   * @param model modelo da página de erro
   * @return template ou redirecionamento com a mensagem
   */
  @ExceptionHandler(MethodArgumentTypeMismatchException.class)
  public String formato(
      MethodArgumentTypeMismatchException ex,
      HttpServletRequest req,
      HttpServletResponse res,
      Model model) {
    String mensagem =
        ex.getMostSpecificCause() instanceof RegraNegocioException regra
            ? regra.getMessage()
            : "O campo \"" + rotuloParametro(ex.getName()) + "\" possui valor inválido.";
    return responder(mensagem, HttpStatus.BAD_REQUEST, req, res, model);
  }

  /**
   * Trata campos obrigatórios não enviados (HTTP 400).
   *
   * @param ex falha ocorrida
   * @param req requisição atual
   * @param res resposta atual
   * @param model modelo da página de erro
   * @return template ou redirecionamento com a mensagem
   */
  @ExceptionHandler(org.springframework.web.bind.MissingServletRequestParameterException.class)
  public String ausente(
      org.springframework.web.bind.MissingServletRequestParameterException ex,
      HttpServletRequest req,
      HttpServletResponse res,
      Model model) {
    return responder(
        "Preencha o campo \"" + rotuloParametro(ex.getParameterName()) + "\".",
        HttpStatus.BAD_REQUEST,
        req,
        res,
        model);
  }

  private static String rotuloParametro(String nome) {
    return switch (nome) {
      case "quantidade" -> "Quantidade";
      case "preco" -> "Preço";
      case "valor" -> "Valor unitário";
      case "custo" -> "Custo";
      case "lote" -> "Lote";
      case "setor" -> "Setor";
      case "produto" -> "Produto";
      case "fornecedor" -> "Fornecedor";
      case "item" -> "Item";
      case "inicio" -> "De";
      case "fim" -> "Até";
      default -> nome;
    };
  }

  static String mensagemBanco(DataAccessException ex) {
    var causa = ex.getMostSpecificCause();
    String estado = causa instanceof SQLException sql ? sql.getSQLState() : null;
    String texto = causa.getMessage() == null ? "" : causa.getMessage();
    if ("23505".equals(estado)) {
      var m = CHAVE_DUPLICADA.matcher(texto);
      if (m.find()) {
        var campos =
            java.util.Arrays.stream(m.group(1).split(",\\s*"))
                .map(c -> ROTULOS.getOrDefault(c, c.replace('_', ' ')))
                .toList();
        return "Já existe um registro com o mesmo " + String.join(" e ", campos) + ".";
      }
      return "Já existe um registro com esses dados.";
    }
    if ("23503".equals(estado))
      return texto.contains("is still referenced")
          ? "Este registro está em uso por outros cadastros ou movimentações e não pode ser"
              + " excluído."
          : "Um dos registros selecionados não existe mais. Atualize a página e tente novamente.";
    if ("P0001".equals(estado)) {
      String linha = texto.lines().findFirst().orElse("").replaceFirst("^ERROR:\\s*", "");
      return linha.isBlank() ? "Operação recusada pelo banco de dados." : linha + ".";
    }
    return "Operação não concluída. Nenhuma alteração foi gravada. Tente novamente.";
  }

  private String responder(
      String mensagem,
      HttpStatus status,
      HttpServletRequest req,
      HttpServletResponse res,
      Model model) {
    String origem = origem(req);
    if (origem != null) {
      var flash = RequestContextUtils.getOutputFlashMap(req);
      flash.put("erroFormulario", mensagem);
      flash.put("formularioAcao", req.getRequestURI());
      flash.put("formularioJson", json(req.getParameterMap()));
      return "redirect:" + origem;
    }
    res.setStatus(status.value());
    model.addAttribute("erro", mensagem);
    model.addAttribute("voltar", req.getHeader("Referer"));
    return "erros/erro";
  }

  /** Caminho da página que enviou o formulário, somente quando for desta mesma aplicação. */
  private static String origem(HttpServletRequest req) {
    if (!"POST".equalsIgnoreCase(req.getMethod())) return null;
    String referer = req.getHeader("Referer");
    if (referer == null) return null;
    try {
      var uri = URI.create(referer);
      if (uri.getHost() == null
          || !uri.getHost().equalsIgnoreCase(req.getServerName())
          || uri.getPort() != req.getServerPort()) return null;
      String caminho = uri.getRawPath();
      if (caminho == null || !caminho.startsWith("/") || caminho.startsWith("//")) return null;
      return caminho + (uri.getRawQuery() == null ? "" : "?" + uri.getRawQuery());
    } catch (IllegalArgumentException ex) {
      return null;
    }
  }

  private static String json(Map<String, String[]> parametros) {
    var sb = new StringBuilder("{");
    for (var e : parametros.entrySet()) {
      if (CAMPOS_OMITIDOS.contains(e.getKey()) || e.getValue().length == 0) continue;
      if (sb.length() > 1) sb.append(',');
      sb.append(texto(e.getKey())).append(':').append(texto(e.getValue()[0]));
    }
    return sb.append('}').toString();
  }

  private static String texto(String valor) {
    var sb = new StringBuilder("\"");
    for (char c : valor.toCharArray()) {
      switch (c) {
        case '"' -> sb.append("\\\"");
        case '\\' -> sb.append("\\\\");
        case '<' -> sb.append("\\u003c");
        default -> {
          if (c < 0x20) sb.append(String.format("\\u%04x", (int) c));
          else sb.append(c);
        }
      }
    }
    return sb.append('"').toString();
  }
}
