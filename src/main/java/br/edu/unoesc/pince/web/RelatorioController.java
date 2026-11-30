package br.edu.unoesc.pince.web;

import br.edu.unoesc.pince.relatorio.*;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/relatorios")
public class RelatorioController {
  private final RelatorioService service;

  public RelatorioController(RelatorioService service) {
    this.service = service;
  }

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
    var filtro = new FiltroRelatorio(inicio, fim, produto, setor);
    var relatorio = service.encontrar(codigo);
    model.addAttribute("tipos", service.tipos());
    model.addAttribute("titulo", relatorio.getTitulo());
    model.addAttribute("colunas", relatorio.getColunas());
    model.addAttribute("pagina", service.gerar(codigo, filtro, pagina));
    model.addAttribute("codigo", codigo);
    model.addAttribute("inicio", inicio);
    model.addAttribute("fim", fim);
    model.addAttribute("produto", produto);
    model.addAttribute("setor", setor);
    return "relatorio/index";
  }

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
        .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=relatorio.csv")
        .contentType(MediaType.parseMediaType("text/csv;charset=UTF-8"))
        .body(bytes);
  }
}
