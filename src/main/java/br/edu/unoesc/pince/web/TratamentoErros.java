package br.edu.unoesc.pince.web;

import br.edu.unoesc.pince.dominio.RegraNegocioException;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@ControllerAdvice
public class TratamentoErros {
  @ExceptionHandler({RegraNegocioException.class, IllegalArgumentException.class})
  @ResponseStatus(HttpStatus.BAD_REQUEST)
  public String regra(RuntimeException ex, Model model) {
    model.addAttribute("erro", ex.getMessage());
    return "erros/erro";
  }

  @ExceptionHandler(DataAccessException.class)
  @ResponseStatus(HttpStatus.CONFLICT)
  public String banco(DataAccessException ex, Model model) {
    model.addAttribute(
        "erro",
        "Operação não concluída. Verifique duplicidades, vínculos, saldos e permissões. Nenhuma"
            + " alteração parcial foi confirmada.");
    return "erros/erro";
  }

  @ExceptionHandler({
    org.springframework.web.method.annotation.MethodArgumentTypeMismatchException.class,
    org.springframework.web.bind.MissingServletRequestParameterException.class
  })
  @ResponseStatus(HttpStatus.BAD_REQUEST)
  public String formato(Exception ex, Model model) {
    model.addAttribute(
        "erro", "Preencha todos os campos necessários e utilize números e datas válidos.");
    return "erros/erro";
  }
}
