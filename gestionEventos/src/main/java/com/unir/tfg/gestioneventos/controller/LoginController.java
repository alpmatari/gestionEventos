/*
 * Portal de Gestión de Eventos
 *
 * Proyecto desarrollado como parte del Trabajo de Fin de Estudios (TFE)
 * del Grado en Ingeniería Informática de la
 * Universidad Internacional de La Rioja (UNIR).
 *
 * Licencia: MIT
 */
package com.unir.tfg.gestioneventos.controller;

import com.unir.tfg.gestioneventos.model.Organizador;
import com.unir.tfg.gestioneventos.service.EmailService;
import com.unir.tfg.gestioneventos.service.OrganizadorService;
import com.unir.tfg.gestioneventos.service.VerificacionEmailService;

import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.validator.internal.constraintvalidators.bv.EmailValidator;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Slf4j
@Controller
public class LoginController {

    private static final EmailValidator EMAIL_VALIDATOR = new EmailValidator();

    private final VerificacionEmailService verificacionEmailService;
    private final EmailService emailService;
    private final OrganizadorService organizadorService;

    public LoginController(VerificacionEmailService verificacionEmailService,
                           EmailService emailService,
                           OrganizadorService organizadorService) {
        this.verificacionEmailService = verificacionEmailService;
        this.emailService = emailService;
        this.organizadorService = organizadorService;
    }

    @GetMapping("/")
    public String inicio() {

        log.info("Entrada encontrada en el gestor de eventos");
        return "login";
    }

    @GetMapping("/login")
    public String mostrarLogin() {
        return "login";
    }

    @GetMapping("/logout")
    public String mostrarLogout(HttpSession session, RedirectAttributes redirectAttributes) {

        if (session != null) {
            session.invalidate();
        }
        redirectAttributes.addFlashAttribute("mensaje", "Has cerrado sesión correctamente.");
        return "redirect:/login";
    }

    @PostMapping("/login/enviar-codigo")
    public String enviarCodigo(@RequestParam("email") String email,
                               HttpSession session,
                               Model model) {

        String emailNormalizado = email != null ? email.trim().toLowerCase() : "";
        if (emailNormalizado.isBlank() || !EMAIL_VALIDATOR.isValid(emailNormalizado, null)) {
            model.addAttribute("error", "Introduce una dirección de correo electrónico válida.");
            model.addAttribute("email", email);
            return "login";
        }

        String codigo = verificacionEmailService.generarCodigoAlfanumerico();

        session.setAttribute("email", email);
        session.setAttribute("codigoEnviado", codigo);

        log.debug("Código ENVIADO: " + codigo);

        try {
            emailService.enviarCodigoVerificacion(emailNormalizado, codigo);
        } catch (Exception e) {
            log.error(e.getMessage());
            return "error";
        }

        model.addAttribute("email", emailNormalizado);
        model.addAttribute("mensaje", "Te hemos enviado un código de verificación de 5 caracteres.");
        return "verificar-codigo";
    }

    @PostMapping("/login/verificar-codigo")
    public String verificarCodigo(@RequestParam("codigoVerificacion") String codigo,
                                  HttpSession session,
                                  Model model,
                                  RedirectAttributes redirectAttributes) {

        String email = (String)session.getAttribute("email");
        String codigoEnviado = (String)session.getAttribute("codigoEnviado");
        String codigoIngresado = codigo != null ? codigo.trim().toUpperCase() : "";

        if (codigoIngresado.isBlank() || !codigoEnviado.equalsIgnoreCase(codigoIngresado)) {
            model.addAttribute("error", "El código introducido no es válido.");
            return "verificar-codigo";
        }

        Organizador organizador = organizadorService.getOrganizadorByEmail(email);

        if (organizador == null){
            organizadorService.crearOrganizador(email);
        }

        session.setAttribute("organizador", organizador);

        redirectAttributes.addFlashAttribute("mensaje", "Sesión iniciada como " + organizador.getEmail());
        return "redirect:/eventos";
    }

    @GetMapping("/error")
    public String mostrarError() {
        return "error";
    }

}
