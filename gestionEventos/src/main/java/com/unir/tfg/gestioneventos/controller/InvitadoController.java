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

import com.unir.tfg.gestioneventos.enums.EstadoInvitacion;
import com.unir.tfg.gestioneventos.model.Evento;
import com.unir.tfg.gestioneventos.model.Invitado;
import com.unir.tfg.gestioneventos.repository.EventoRepository;
import com.unir.tfg.gestioneventos.service.EventoService;
import com.unir.tfg.gestioneventos.service.InvitadoService;
import jakarta.persistence.EntityNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.security.Principal;

@Slf4j
@Controller
@RequestMapping("/eventos")
public class InvitadoController {

    private final EventoService eventoService;
    private final InvitadoService invitadoService;
    private final EventoRepository eventoRepository;

    public InvitadoController(
            EventoService eventoService,
            InvitadoService invitadoService,
            EventoRepository eventoRepository) {

        this.eventoService = eventoService;
        this.invitadoService = invitadoService;
        this.eventoRepository = eventoRepository;
    }

    @GetMapping("/{id}/importar-invitados")
    public String mostrarFormularioImportacion(
            @PathVariable Long id,
            Principal principal,
            Model model) {

        Evento evento = eventoService.buscarPorId(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "No se ha encontrado el evento: " + id
                        )
                );

        model.addAttribute("evento", evento);

        return "invitados-importar";
    }

    @PostMapping("/{id}/importar-invitados")
    public String importarInvitados(
            @PathVariable Long id,
            @RequestParam("archivo") MultipartFile archivo,
            Principal principal,
            Model model,
            RedirectAttributes redirectAttributes) {

        boolean bError = false;

        try {

            // Comprobar que el evento pertenece al organizador
            Evento evento = eventoRepository.findById(id)
                    .orElseThrow(() ->
                            new IllegalArgumentException(
                                    "No se ha encontrado el evento."
                            )
                    );

            model.addAttribute("evento", evento);

            // Importar invitados
            int total = invitadoService.importarCSV(evento, archivo);

            redirectAttributes.addFlashAttribute(
                    "mensaje",
                    "Se han importado correctamente "
                            + total + " invitados."
            );

        } catch (IOException | IllegalArgumentException e) {

            bError = true;

            log.error(e.getMessage());

            model.addAttribute("error", e.getMessage());

        }

        if (bError) {
            return "invitados-importar";
        }

        return "redirect:/eventos/" + id;
    }

    @GetMapping("/responder/{token}")
    public String responderInvitacion(
            @PathVariable String token,
            @RequestParam String respuesta,
            Model model) {

        try {

            EstadoInvitacion estado = EstadoInvitacion.valueOf(respuesta.toUpperCase());

            if (estado != EstadoInvitacion.ACEPTADA && estado != EstadoInvitacion.RECHAZADA) {
                throw new IllegalArgumentException("Respuesta no válida");
            }

            invitadoService.responderInvitacion(token, estado);

            model.addAttribute("mensaje",
                    estado == EstadoInvitacion.ACEPTADA
                            ? "Has aceptado la invitación correctamente."
                            : "Has rechazado la invitación correctamente.");

            return "respuesta";

        } catch (EntityNotFoundException e) {

            model.addAttribute("mensaje",
                    "No se ha encontrado la invitación.");

            return "respuesta";

        } catch (IllegalArgumentException e) {

            model.addAttribute("mensaje",
                    "La respuesta proporcionada no es válida.");

            return "respuesta";
        }
    }

    @GetMapping("/{id}/invitados/nuevo")
    public String nuevoInvitado(@PathVariable Long id,
                                Model model) {

        Evento evento = eventoService.obtenerEvento(id);

        model.addAttribute("evento", evento);
        model.addAttribute("invitado", new Invitado());

        return "formulario-invitado";
    }

    @PostMapping("/{id}/invitados/guardar")
    public String guardarInvitado(
            @PathVariable Long id,
            @ModelAttribute("invitado") Invitado invitado,
            Model model) {

        try {

            if (invitado.getId() == null) {

                // Crear nuevo invitado
                invitadoService.crearInvitado(id, invitado);

            } else {

                // Actualizar invitado existente
                invitadoService.actualizarInvitado(id, invitado.getId(), invitado);
            }

            return "redirect:/eventos/" + id;

        } catch (IllegalArgumentException e) {

            model.addAttribute("evento",
                    eventoService.obtenerEvento(id));

            model.addAttribute("error", e.getMessage());

            return "formulario-invitado";
        }
    }

    @PostMapping("/{id}/invitados/{idInvitado}/eliminar")
    public String eliminarInvitado(
            @PathVariable Long id,
            @PathVariable Long idInvitado) {

        invitadoService.eliminarInvitado(id, idInvitado);

        return "redirect:/eventos/" + id;
    }

    @GetMapping("/{id}/invitados/{idInvitado}")
    public String editarInvitado(
            @PathVariable Long id,
            @PathVariable Long idInvitado,
            Model model) {

        Evento evento = eventoService.obtenerEvento(id);

        Invitado invitado = invitadoService.obtenerInvitado(id, idInvitado);

        model.addAttribute("evento", evento);
        model.addAttribute("invitado", invitado);

        return "formulario-invitado";
    }
}