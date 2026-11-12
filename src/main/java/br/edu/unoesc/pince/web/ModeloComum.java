package br.edu.unoesc.pince.web;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import br.edu.unoesc.pince.seguranca.Acesso;
@ControllerAdvice
public class ModeloComum {
 @org.springframework.beans.factory.annotation.Autowired private org.springframework.core.env.Environment ambiente;
 @ModelAttribute("modoDemonstracao")public boolean demonstracao(){return ambiente.acceptsProfiles(org.springframework.core.env.Profiles.of("demonstracao"));}
 private final Acesso acesso;public ModeloComum(Acesso acesso){this.acesso=acesso;}
 @ModelAttribute("usuarioAtual")public Acesso.UsuarioAtual usuario(){var auth=SecurityContextHolder.getContext().getAuthentication();return auth!=null&&auth.getPrincipal() instanceof UserDetails?acesso.atual():null;}
}
