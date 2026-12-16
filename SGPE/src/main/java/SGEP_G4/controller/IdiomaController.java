package SGEP_G4.controller;

import SGEP_G4.service.UsuarioService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.net.URI;
import java.security.Principal;
import java.util.Locale;
import java.util.regex.Pattern;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.LocaleResolver;
import org.springframework.web.servlet.view.RedirectView;

@Controller
@RequiredArgsConstructor
public class IdiomaController {

    private static final Pattern RUTA_LOCAL = Pattern.compile("/(?:[A-Za-z0-9_-]+/)*[A-Za-z0-9_-]*");

    private final UsuarioService usuarioService;
    private final LocaleResolver localeResolver;

    @PostMapping("/idioma")
    public RedirectView cambiarIdioma(@RequestParam String lang,
            @RequestParam(defaultValue = "/") String volver, Principal principal,
            HttpServletRequest request, HttpServletResponse response) {
        Locale idioma = switch (lang) {
            case "es" -> Locale.of("es");
            case "en" -> Locale.ENGLISH;
            default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        };

        if (principal != null) {
            usuarioService.actualizarIdioma(principal.getName(), lang);
        }
        localeResolver.setLocale(request, response, idioma);

        var destino = new RedirectView(rutaInterna(volver), true);
        destino.setExposeModelAttributes(false);
        return destino;
    }

    private String rutaInterna(String volver) {
        try {
            URI uri = URI.create(volver);
            String ruta = uri.getRawPath();
            if (!volver.startsWith("//") && !uri.isAbsolute() && uri.getRawAuthority() == null
                    && uri.getRawFragment() == null && ruta != null && RUTA_LOCAL.matcher(ruta).matches()) {
                return uri.getRawQuery() == null ? ruta : ruta + "?" + uri.getRawQuery();
            }
        } catch (IllegalArgumentException ex) {
            // La ruta proviene del formulario y puede estar mal formada.
        }
        return "/";
    }
}
