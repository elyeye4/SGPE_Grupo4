package SGEP_G4.controller;

import SGEP_G4.domain.Usuario;
import SGEP_G4.service.UsuarioService;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
@RequestMapping("/perfil")
public class PerfilController {

    private final UsuarioService usuarioService;
    private final MessageSource messageSource;

    @GetMapping
    public String consultar(Model model, Principal principal) {
        model.addAttribute("usuario", usuarioService
                .getUsuarioPorUsername(principal.getName()).orElseThrow());
        return "perfil/consulta";
    }

    @GetMapping("/modificar")
    public String modificar(Model model, Principal principal) {
        model.addAttribute("usuario", usuarioService
                .getUsuarioPorUsername(principal.getName()).orElseThrow());
        return "perfil/formulario";
    }

    @PostMapping("/guardar")
    public String guardar(@Valid @ModelAttribute("usuario") Usuario usuario,
            BindingResult result, Principal principal,
            RedirectAttributes redirectAttributes) {
        if (!result.hasErrors()) {
            try {
                usuarioService.actualizarPerfil(principal.getName(), usuario);
            } catch (IllegalArgumentException e) {
                result.rejectValue("correo", "perfil.error.correoDuplicado");
            } catch (DataIntegrityViolationException e) {
                result.rejectValue("correo", "perfil.error.correoDuplicado");
            }
        }
        if (result.hasErrors()) {
            return "perfil/formulario";
        }
        redirectAttributes.addAttribute("todoOk", messageSource.getMessage(
                "perfil.actualizado", null, Locale.getDefault()));
        return "redirect:/perfil";
    }
}
