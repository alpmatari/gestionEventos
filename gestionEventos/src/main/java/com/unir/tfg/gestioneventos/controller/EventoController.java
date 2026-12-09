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

import com.unir.tfg.gestioneventos.model.Evento;
import com.unir.tfg.gestioneventos.model.Invitado;
import com.unir.tfg.gestioneventos.model.Organizador;
import com.unir.tfg.gestioneventos.service.EventoService;
import com.unir.tfg.gestioneventos.service.InvitadoService;
import jakarta.mail.MessagingException;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Slf4j
@Controller
@RequestMapping("/eventos")
public class EventoController {

    private final EventoService eventoService;
    private final InvitadoService invitadoService;

    public EventoController(EventoService eventoService, InvitadoService invitadoService) {
        this.eventoService = eventoService;
        this.invitadoService = invitadoService;
    }

    // Mostrar formulario para CREAR evento
    @GetMapping("/nuevo")
    public String mostrarFormularioCrear(Model model) {

        model.addAttribute("evento", new Evento());
        model.addAttribute("modoEdicion", false);
        return "formulario";
    }

    // Mostrar formulario para EDITAR evento existente
    @GetMapping("/{id}/editar")
    public String mostrarFormularioEditar(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        return eventoService.buscarPorId(id)
                .map(evento -> {
                    model.addAttribute("evento", evento);
                    model.addAttribute("modoEdicion", true);
                    return "formulario";
                })
                .orElseGet(() -> {
                    log.error("El evento solicitado no existe: id = " + id);
                    redirectAttributes.addFlashAttribute("error", "El evento solicitado no existe.");
                    return "redirect:/eventos";
                });
    }

    // Guardar (crear o actualizar) evento
    @PostMapping("/guardar")
    public String guardarEvento(@Valid @ModelAttribute("evento") Evento evento,
                                BindingResult bindingResult,
                                HttpSession session,
                                Model model,
                                RedirectAttributes redirectAttributes) {

        boolean modoEdicion = evento.getId() != null;

        if (bindingResult.hasErrors()) {
            model.addAttribute("evento", evento);
            model.addAttribute("modoEdicion", modoEdicion);
            return "formulario";
        }

        Organizador organizador = (Organizador)session.getAttribute("organizador");
        List<Invitado> listaInvitados = eventoService.listarInvitadosDeEvento(evento.getId());

        evento.setOrganizador(organizador);
        evento.setInvitados(listaInvitados);

        eventoService.guardar(evento);

        redirectAttributes.addFlashAttribute(
                "mensaje",
                modoEdicion ? "Evento actualizado correctamente." : "Evento creado correctamente."
        );

        log.info("Se ha actualizado en evento con id = " + evento.getId());

        return "redirect:/eventos/" + evento.getId();
    }

    @GetMapping("/{id}")
    public String verDetalleEvento(@PathVariable Long id,
                                   HttpSession session,
                                   Model model,
                                   RedirectAttributes redirectAttributes) {

        Organizador organizador = (Organizador) session.getAttribute("organizador");
        String emailUsuario = organizador != null ? organizador.getEmail() : "";

        return eventoService.buscarPorId(id)
                .map(evento -> {
                    List<Invitado> invitados = eventoService.listarInvitadosDeEvento(id);
                    EventoService.ResumenInvitados resumen = eventoService.calcularResumen(invitados);

                    model.addAttribute("email", emailUsuario);
                    model.addAttribute("evento", evento);
                    model.addAttribute("invitados", invitados);
                    model.addAttribute("resumen", resumen);
                    return "detalle-evento";
                })
                .orElseGet(() -> {
                    log.error("El evento no existe. id = " + id);
                    redirectAttributes.addFlashAttribute("error", "El evento no existe.");
                    return "redirect:/eventos";
                });
    }

    @PostMapping("/{id}/invitados/enviar")
    public String enviarInvitaciones(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        try {

            int total = invitadoService.enviarInvitaciones(id);

            redirectAttributes.addFlashAttribute(
                    "mensaje",
                    "Se han enviado correctamente " + total +
                            " invitaciones."
            );

            log.info("Invitaciones enviadas para el evento con id = " + id);

        } catch (IllegalArgumentException e) {

            log.error(e.getMessage());

            redirectAttributes.addFlashAttribute(
                    "error", e.getMessage());

        } catch (MessagingException e) {

            log.error(e.getMessage());

            redirectAttributes.addFlashAttribute(
                    "error",
                    "Se ha producido un error al enviar las invitaciones."
            );
        }

        return "redirect:/eventos/" + id;
    }

    @PostMapping("/{id}/eliminar")
    public String eliminarEvento(@PathVariable Long id,
                                 RedirectAttributes redirectAttributes) {

        try {
            eventoService.eliminarEvento(id);

            redirectAttributes.addFlashAttribute(
                    "mensaje",
                    "El evento se ha eliminado correctamente."
            );

        } catch (Exception e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    "No se ha podido eliminar el evento."
            );
        }

        return "redirect:/eventos";
    }

}