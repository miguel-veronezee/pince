package br.edu.unoesc.pince.web;

import br.edu.unoesc.pince.relatorio.*;
import br.edu.unoesc.pince.dominio.RegraNegocioException;
import java.time.LocalDate;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

/**
 * Rotas dos relatórios: exibição paginada e exportação em CSV.
 *
 * <p>O tipo de relatório é escolhido pelo código; a montagem da consulta é polimórfica (ver
 * {@link Relatorio}).
 */
@Controller
@RequestMapping("/relatorios")
public class RelatorioController {
  private final RelatorioService service;

  /**
   * @param service serviço de relatórios
   */
  public RelatorioController(RelatorioService service) {
    this.service = service;
  }

  /**
   * Exibe um relatório na tela. Código desconhecido volta ao relatório de estoque mínimo com aviso;
   * filtros inválidos geram mensagem e lista vazia.
   *
   * @param codigo código do relatório
   * @param inicio data inicial
   * @param fim data final
   * @param produto filtro de produto
   * @param setor filtro de setor
   * @param pagina página desejada
   * @param model modelo da página
   * @return nome do template
   */
  @GetMapping
  public String pagina(
      @RequestParam(defaultValue = "estoque-minimo") String codigo,
      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
          LocalDate inicio,
      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim,
      @RequestParam(required = false) Integer produto,
      @RequestParam(required = false) Integer setor,
      @RequestParam(defaultValue = "1") long pagina,
      Model model) {
    Relatorio relatorio;
    try {
      relatorio = service.encontrar(codigo);
    } catch (RegraNegocioException ex) {
      codigo = "estoque-minimo";
      relatorio = service.encontrar(codigo);
      model.addAttribute("erroFiltro", ex.getMessage());
    }
    model.addAttribute("tipos", service.tipos());
    model.addAttribute("produtos", service.produtos());
    model.addAttribute("setores", service.setores());
    model.addAttribute("titulo", relatorio.getTitulo());
    model.addAttribute("colunas", relatorio.getColunas());
    model.addAttribute("periodo", codigo.equals("saidas") || codigo.equals("consumo"));
    try {
      var filtro = new FiltroRelatorio(inicio, fim, produto, setor);
      model.addAttribute("pagina", service.gerar(codigo, filtro, pagina));
    } catch (RegraNegocioException ex) {
      model.addAttribute("erroFiltro", ex.getMessage());
      model.addAttribute("pagina", new br.edu.unoesc.pince.Pagina<List<String>>(List.of(), 1, 20, 0));
    }
    model.addAttribute("codigo", codigo);
    model.addAttribute("inicio", inicio);
    model.addAttribute("fim", fim);
    model.addAttribute("produto", produto);
    model.addAttribute("setor", setor);
    return "relatorio/index";
  }

  /**
   * Exporta o relatório em CSV (UTF-8).
   *
   * @param codigo código do relatório
   * @param inicio data inicial
   * @param fim data final
   * @param produto filtro de produto
   * @param setor filtro de setor
   * @return arquivo para download
   */
  @GetMapping("/csv")
  public ResponseEntity<byte[]> csv(
      @RequestParam String codigo,
      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
          LocalDate inicio,
      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim,
      @RequestParam(required = false) Integer produto,
      @RequestParam(required = false) Integer setor) {
    byte[] bytes = service.exportar(codigo, new FiltroRelatorio(inicio, fim, produto, setor));
    return ResponseEntity.ok()
        .header(
            HttpHeaders.CONTENT_DISPOSITION,
            "attachment; filename=relatorio-"
                + codigo.replaceAll("[^a-z-]", "")
                + "-"
                + LocalDate.now()
                + ".csv")
        .contentType(MediaType.parseMediaType("text/csv;charset=UTF-8"))
        .body(bytes);
  }
}
