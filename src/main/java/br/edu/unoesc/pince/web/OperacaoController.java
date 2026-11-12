package br.edu.unoesc.pince.web;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import br.edu.unoesc.pince.estoque.EstoqueService;
import br.edu.unoesc.pince.cadastro.VinculoService;
import br.edu.unoesc.pince.seguranca.Acesso;

@Controller
public class OperacaoController {
 private final EstoqueService estoque;private final VinculoService vinculos;private final Acesso acesso;
 public OperacaoController(EstoqueService estoque,VinculoService vinculos,Acesso acesso){this.estoque=estoque;this.vinculos=vinculos;this.acesso=acesso;}
 @GetMapping("/estoque")public String formulario(Model model){acesso.exigir("OPERADOR");model.addAttribute("lotes",estoque.lotes());model.addAttribute("setores",estoque.setores());model.addAttribute("chave",UUID.randomUUID());return "estoque";}
 @PostMapping("/estoque")public String movimentar(@RequestParam String tipo,@RequestParam Integer lote,@RequestParam Integer setor,@RequestParam BigDecimal quantidade,@RequestParam(required=false)BigDecimal valor,@RequestParam UUID chave,RedirectAttributes flash){long id=estoque.movimentar(tipo,lote,setor,quantidade,valor,chave);flash.addFlashAttribute("mensagem","Movimentação "+id+" confirmada. Reenvios com a mesma chave não duplicam o lançamento.");return "redirect:/historico?lote="+lote;}
 @GetMapping("/historico")public String historico(@RequestParam(required=false)Integer lote,@RequestParam(required=false)Integer produto,@RequestParam(required=false)Integer setor,@RequestParam(defaultValue="")String tipo,
  @RequestParam(required=false)@DateTimeFormat(iso=DateTimeFormat.ISO.DATE)LocalDate inicio,@RequestParam(required=false)@DateTimeFormat(iso=DateTimeFormat.ISO.DATE)LocalDate fim,@RequestParam(defaultValue="1")long pagina,Model model){
  model.addAttribute("pagina",estoque.consultar(lote,produto,setor,tipo,inicio,fim,pagina));model.addAttribute("lotes",estoque.lotes());model.addAttribute("setores",estoque.setores());
  model.addAttribute("lote",lote);model.addAttribute("produto",produto);model.addAttribute("setor",setor);model.addAttribute("tipo",tipo);model.addAttribute("inicio",inicio);model.addAttribute("fim",fim);return "historico";
 }
 @GetMapping("/custos-iniciais")public String custos(Model model){model.addAttribute("lotes",estoque.custosPendentes());return "custos";}
 @PostMapping("/custos-iniciais")public String custo(@RequestParam Integer lote,@RequestParam BigDecimal custo,RedirectAttributes flash){estoque.definirCusto(lote,custo);flash.addFlashAttribute("mensagem","Custo inicial registrado com auditoria.");return "redirect:/custos-iniciais";}
 @GetMapping("/vinculos")public String vinculos(Model model){model.addAttribute("vinculos",vinculos.listar());model.addAttribute("produtos",vinculos.produtos());model.addAttribute("fornecedores",vinculos.fornecedores());return "vinculos";}
 @PostMapping("/vinculos")public String vincular(@RequestParam int produto,@RequestParam int fornecedor,@RequestParam BigDecimal preco,@RequestParam String referencia,RedirectAttributes flash){vinculos.salvar(produto,fornecedor,preco,referencia);flash.addFlashAttribute("mensagem","Vínculo salvo.");return "redirect:/vinculos";}
 @GetMapping("/disponibilidade")public String disponibilidade(@RequestParam(defaultValue="")String busca,@RequestParam(defaultValue="false")boolean semEstoque,@RequestParam(defaultValue="1")long pagina,Model model){model.addAttribute("pagina",estoque.disponibilidade(busca,semEstoque,pagina));model.addAttribute("busca",busca);model.addAttribute("semEstoque",semEstoque);return "disponibilidade";}}