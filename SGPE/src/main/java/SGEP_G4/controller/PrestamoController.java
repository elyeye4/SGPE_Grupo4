package SGEP_G4.controller;

import SGEP_G4.service.PrestamoService;
import java.security.Principal;
import java.time.LocalDate;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

// Gestión de préstamos por parte del administrador
@Controller
@RequiredArgsConstructor
@RequestMapping("/prestamo")
public class PrestamoController {

    private final PrestamoService prestamoService;
    private final MessageSource messageSource;

    @GetMapping("/pendientes")
    public String pendientes(Model model) {
        var solicitudes = prestamoService.getSolicitudesPendientes();
        model.addAttribute("solicitudes", solicitudes);
        model.addAttribute("totalPendientes", solicitudes.size());
        return "prestamo/pendientes";
    }

    // HU18 - Aprobar préstamo
    @PostMapping("/aprobar")
    public String aprobar(@RequestParam Integer idPrestamo,
            Principal principal,
            RedirectAttributes redirectAttributes) {

        String titulo = "todoOk";
        String mensaje = "prestamo.aprobado";

        try {
            prestamoService.aprobarSolicitud(idPrestamo, principal.getName());
        } catch (IllegalStateException e) {
            // El servicio indica el motivo con la clave del mensaje
            titulo = "error";
            mensaje = e.getMessage();
        }

        redirectAttributes.addAttribute(titulo,
                messageSource.getMessage(mensaje, null, LocaleContextHolder.getLocale()));
        return "redirect:/prestamo/pendientes";
    }

    @PostMapping("/rechazar")
    public String rechazar(@RequestParam Integer idPrestamo,
            @RequestParam(required = false) String motivo,
            Principal principal,
            RedirectAttributes redirectAttributes) {

        String titulo = "todoOk";
        String mensaje = "prestamo.rechazado";

        try {
            prestamoService.rechazarSolicitud(idPrestamo, motivo,
                    principal.getName());
        } catch (IllegalStateException e) {
            titulo = "error";
            mensaje = e.getMessage();
        }

        redirectAttributes.addAttribute(titulo,
                messageSource.getMessage(mensaje, null, LocaleContextHolder.getLocale()));
        return "redirect:/prestamo/pendientes";
    }

    @GetMapping("/activos")
    public String activos(Model model) {
        var prestamos = prestamoService.getPrestamosActivos();
        model.addAttribute("prestamos", prestamos);
        model.addAttribute("totalActivos", prestamos.size());
        model.addAttribute("hoy", LocalDate.now());
        return "prestamo/activos";
    }

    @PostMapping("/devolver")
    public String devolver(@RequestParam Integer idPrestamo,
            @RequestParam(required = false) String observaciones,
            Principal principal,
            RedirectAttributes redirectAttributes) {

        String titulo = "todoOk";
        String mensaje = "devolucion.registrada";

        try {
            prestamoService.registrarDevolucion(idPrestamo, observaciones,
                    principal.getName());
        } catch (IllegalStateException e) {
            titulo = "error";
            mensaje = e.getMessage();
        }

        redirectAttributes.addAttribute(titulo,
                messageSource.getMessage(mensaje, null, LocaleContextHolder.getLocale()));
        return "redirect:/prestamo/activos";
    }
}
