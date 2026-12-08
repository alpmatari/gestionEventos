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
import com.unir.tfg.gestioneventos.model.Organizador;
import com.unir.tfg.gestioneventos.service.EventoService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import java.util.List;

@Controller
public class PanelController {

    @Autowired
    EventoService eventoService;

    @GetMapping("/eventos")
    public String mostrarEventos(HttpSession session,
                                 Model model) {
        Organizador organizador = (Organizador) session.getAttribute("organizador");

        List<Evento> eventos = eventoService.listarPorOrganizador(organizador.getId());
        model.addAttribute("eventos", eventos);

        return "eventos";
    }
}
