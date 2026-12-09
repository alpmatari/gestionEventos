/*
 * Portal de Gestión de Eventos
 *
 * Proyecto desarrollado como parte del Trabajo de Fin de Estudios (TFE)
 * del Grado en Ingeniería Informática de la
 * Universidad Internacional de La Rioja (UNIR).
 *
 * Licencia: MIT
 */
package com.unir.tfg.gestioneventos.service;

import com.unir.tfg.gestioneventos.enums.EstadoInvitacion;
import com.unir.tfg.gestioneventos.model.Evento;
import com.unir.tfg.gestioneventos.model.Invitado;
import com.unir.tfg.gestioneventos.repository.EventoRepository;
import com.unir.tfg.gestioneventos.repository.InvitadoRepository;
import jakarta.mail.MessagingException;
import jakarta.persistence.EntityNotFoundException;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class InvitadoService {

    private final EventoRepository eventoRepository;
    private final InvitadoRepository invitadoRepository;
    private final TokenGeneratorService tokenGeneratorService;
    private final EmailService emailService;

    public InvitadoService(EventoRepository eventoRepository,
                           InvitadoRepository invitadoRepository,
                           TokenGeneratorService tokenGeneratorService,
                           EmailService emailService) {

        this.eventoRepository = eventoRepository;
        this.invitadoRepository = invitadoRepository;
        this.tokenGeneratorService = tokenGeneratorService;
        this.emailService = emailService;
    }

    @Transactional
    public int importarCSV(Evento evento, MultipartFile archivo)
            throws IOException {

        if (archivo == null || archivo.isEmpty()) {
            throw new IllegalArgumentException("Debe seleccionar un fichero CSV.");
        }

        if (!archivo.getOriginalFilename()
                .toLowerCase()
                .endsWith(".csv")) {

            throw new IllegalArgumentException("El fichero debe tener formato CSV."
            );
        }

        List<Invitado> invitados = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(
                        archivo.getInputStream(),
                        StandardCharsets.UTF_8))) {

            CSVFormat formato = CSVFormat.DEFAULT.builder()
                    .setHeader()
                    .setSkipHeaderRecord(true)
                    .setIgnoreHeaderCase(true)
                    .setTrim(true)
                    .build();

            try (CSVParser parser = formato.parse(reader)) {

                validarCabeceras(parser);

                for (CSVRecord registro : parser) {

                    String nombre = registro.get("nombre");
                    String apellidos = registro.get("apellidos");
                    String email = registro.get("email");
                    String telefono = registro.get("telefono");

                    if (nombre.isBlank() || apellidos.isBlank() || email.isBlank()) {
                        throw new IllegalArgumentException("Hay registros con campos obligatorios vacíos. Registro: " + registro.getRecordNumber());
                    }

                    Invitado invitado = new Invitado();

                    invitado.setEvento(evento);
                    invitado.setNombre(nombre);
                    invitado.setApellidos(apellidos);
                    invitado.setEmail(email);
                    invitado.setTelefono(telefono);

                    // Estado inicial de asistencia
                    invitado.setAsistencia(String.valueOf(EstadoInvitacion.PENDIENTE));

                    // Token único de respuesta
                    invitado.setTokenRespuesta(tokenGeneratorService.generarToken());

                    invitados.add(invitado);
                }
            }
        }

        if (invitados.isEmpty()) {
            throw new IllegalArgumentException("El fichero CSV no contiene invitados.");
        }

        invitadoRepository.saveAll(invitados);

        return invitados.size();
    }

    private void validarCabeceras(CSVParser parser) {

        List<String> cabeceras = parser.getHeaderNames();

        List<String> obligatorias = List.of(
                "nombre",
                "apellidos",
                "email",
                "telefono"
        );

        for (String cabecera : obligatorias) {

            boolean existe = cabeceras.stream()
                    .anyMatch(c -> c.trim().equalsIgnoreCase(cabecera));

            if (!existe) {
                throw new IllegalArgumentException("Falta la columna obligatoria: " + cabecera
                );
            }
        }
    }

    public int enviarInvitaciones(Long eventoId) throws MessagingException {

        // Comprobar que el evento pertenece al organizador
        Evento evento = eventoRepository
                .findById(eventoId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Evento no encontrado"));

        // Recuperar los invitados del evento con estado PENDIENTE
        List<Invitado> invitados = invitadoRepository.findByEventoIdAndAsistenciaOrderByNombreAsc(eventoId,EstadoInvitacion.PENDIENTE.name());

        if (invitados.isEmpty()) {
            throw new IllegalArgumentException("El evento no tiene invitaciones pendientes de envío.");
        }

        int numEnvios = 0;

        // Enviar una invitación individual a cada invitado
        for (Invitado invitado : invitados) {
            if (invitado.getAsistencia().equals(String.valueOf(EstadoInvitacion.PENDIENTE))) {
            emailService.enviarInvitacion(evento, invitado);
                numEnvios++;
            }
        }

        return numEnvios;
    }

    public void responderInvitacion(String token, EstadoInvitacion respuesta) {

        Invitado invitado = invitadoRepository
                .findByTokenRespuesta(token)
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "Invitación no encontrada"));

        invitado.setAsistencia(String.valueOf(respuesta));
        invitado.setFechaRespuesta(LocalDateTime.now());

        invitadoRepository.save(invitado);
    }

    public Invitado crearInvitado(Long idEvento, Invitado invitado) {

        Evento evento = eventoRepository.findById(idEvento)
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "No se ha encontrado el evento"));

        invitado.setEvento(evento);

        // Estado inicial de la invitación
        invitado.setAsistencia(String.valueOf(EstadoInvitacion.PENDIENTE));

        return invitadoRepository.save(invitado);
    }

    public void eliminarInvitado(Long idEvento, Long idInvitado) {

        Invitado invitado = invitadoRepository.findById(idInvitado)
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "No se ha encontrado el invitado"));

        if (invitado.getEvento() == null ||
                !invitado.getEvento().getId().equals(idEvento)) {

            throw new EntityNotFoundException(
                    "El invitado no pertenece a este evento");
        }

        invitadoRepository.delete(invitado);
    }

    public Invitado obtenerInvitado(Long idEvento, Long idInvitado) {

        Invitado invitado = invitadoRepository.findById(idInvitado)
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "No se ha encontrado el invitado"));

        if (invitado.getEvento() == null ||
                !invitado.getEvento().getId().equals(idEvento)) {

            throw new EntityNotFoundException(
                    "El invitado no pertenece a este evento");
        }

        return invitado;
    }

    public Invitado actualizarInvitado(
            Long idEvento,
            Long idInvitado,
            Invitado datosInvitado) {

        Invitado invitado = obtenerInvitado(idEvento, idInvitado);

        // Actualizar únicamente los datos editables
        invitado.setNombre(datosInvitado.getNombre());
        invitado.setApellidos(datosInvitado.getApellidos());
        invitado.setEmail(datosInvitado.getEmail());
        invitado.setTelefono(datosInvitado.getTelefono());

        return invitadoRepository.save(invitado);
    }

}