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
import jakarta.mail.internet.MimeMessage;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class EventoService {

    private final EventoRepository eventoRepository;
    private final InvitadoRepository invitadoRepository;

    private final JavaMailSender mailSender;
    private final String remitente;

    public EventoService(EventoRepository eventoRepository,
                         InvitadoRepository invitadoRepository,
                         JavaMailSender mailSender,
                         @Value("${spring.mail.username}") String remitente) {
        this.eventoRepository = eventoRepository;
        this.invitadoRepository = invitadoRepository;
        this.mailSender = mailSender;
        this.remitente = remitente;
    }

    public List<Evento> listarTodos() {
        return eventoRepository.findAll();
    }

    public Optional<Evento> buscarPorId(Long id) {
        return eventoRepository.findById(id);
    }

    public Evento obtenerEvento(Long id) {

        return eventoRepository
                .findById(id)
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "No se ha encontrado el evento"));
    }

    public Evento guardar(Evento evento) {
        return eventoRepository.save(evento);
    }

    public List<Evento> listarPorOrganizador(Long organizadorId) {
        return eventoRepository.findByOrganizadorIdOrderByFechaAscHoraAsc(organizadorId);
    }

    public List<Invitado> listarInvitadosDeEvento(Long eventoId) {
        return invitadoRepository.findByEventoIdOrderByNombreAsc(eventoId);
    }

    public ResumenInvitados calcularResumen(List<Invitado> invitados) {
        int total = invitados.size();
        int aceptados = 0;
        int rechazados = 0;
        int pendientes = 0;

        for (Invitado inv : invitados) {
            if (inv.getAsistencia().equals(String.valueOf(EstadoInvitacion.ACEPTADA))) {
                aceptados++;
            } else if (inv.getAsistencia().equals(String.valueOf(EstadoInvitacion.RECHAZADA))) {
                rechazados++;
            } else {
                pendientes++;
            }
        }
        return new ResumenInvitados(total, aceptados, rechazados, pendientes);
    }

    public record ResumenInvitados(int total, int aceptados, int rechazados, int pendientes) {
    }

    public void enviarInvitacionHtml(
            String emailDestino,
            String codigo,
            String nombreEvento,
            String fechaConfirmacion,
            String fechaEvento,
            String horaEvento,
            String ubicacion,
            String observaciones,
            String urlAceptar,
            String urlRechazar
    ) throws MessagingException {

        MimeMessage mensaje = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(mensaje, true, "UTF-8");

        helper.setFrom(remitente);
        helper.setTo(emailDestino);
        helper.setSubject("Gestor de Eventos Privados - ¡Has sido invitado a " + nombreEvento + "!");

        String html = """
            <!DOCTYPE html>
            <html lang="es">
            <head>
              <meta charset="UTF-8">
            </head>
            <body style="margin:0; padding:24px; background-color:#f3f5f8; font-family:Arial, Helvetica, sans-serif; color:#1f2937;">
              <table width="100%%" cellpadding="0" cellspacing="0" border="0" style="max-width:640px; margin:0 auto; background-color:#ffffff; border-radius:6px; overflow:hidden; box-shadow:0 2px 8px rgba(0,0,0,0.08);">
                <!-- Cabecera -->
                <tr>
                  <td style="background-color:#1e4e8c; padding:16px 24px; color:#ffffff; font-size:18px; font-weight:bold;">
                    📅  |  Gestor de Eventos Privados
                  </td>
                </tr>

                <!-- Cuerpo -->
                <tr>
                  <td style="padding:28px 32px;">
                    <h1 style="margin:0 0 20px 0; text-align:center; font-size:24px; color:#111827;">
                      ¡Has sido invitado a un evento!
                    </h1>

                    <p style="margin:0 0 12px 0; font-size:15px; line-height:1.5;">Hola,</p>
                    <p style="margin:0 0 8px 0; font-size:15px; line-height:1.5;">
                      El organizador del evento te ha invitado a asistir al siguiente evento.
                    </p>
                    <p style="margin:0 0 22px 0; font-size:15px; line-height:1.5;">
                      Por favor, confirma tu asistencia antes del <strong>%s</strong>.
                    </p>

                    <!-- Tarjeta del evento -->
                    <table width="100%%" cellpadding="0" cellspacing="0" border="0" style="border:1px solid #d1d5db; border-radius:6px; overflow:hidden; margin-bottom:26px;">
                      <tr>
                        <td colspan="2" style="background-color:#e9eef5; padding:12px 16px; font-size:17px; font-weight:bold; color:#1e3a5f; border-bottom:1px solid #d1d5db;">
                          📅  %s
                        </td>
                      </tr>
                      <tr>
                        <td width="130" style="padding:10px 16px; font-size:14px; font-weight:bold; color:#374151; border-bottom:1px solid #e5e7eb;">
                          📅 Fecha:
                        </td>
                        <td style="padding:10px 16px; font-size:14px; color:#111827; border-bottom:1px solid #e5e7eb;">
                          %s
                        </td>
                      </tr>
                      <tr>
                        <td style="padding:10px 16px; font-size:14px; font-weight:bold; color:#374151; border-bottom:1px solid #e5e7eb;">
                          🕐 Hora:
                        </td>
                        <td style="padding:10px 16px; font-size:14px; color:#111827; border-bottom:1px solid #e5e7eb;">
                          %s
                        </td>
                      </tr>
                      <tr>
                        <td style="padding:10px 16px; font-size:14px; font-weight:bold; color:#374151; border-bottom:1px solid #e5e7eb;">
                          📍 Ubicación:
                        </td>
                        <td style="padding:10px 16px; font-size:14px; color:#111827; border-bottom:1px solid #e5e7eb;">
                          %s
                        </td>
                      </tr>
                      <tr>
                        <td colspan="2" style="padding:12px 16px; font-size:14px; color:#111827;">
                          <div style="font-weight:bold; color:#1e3a5f; margin-bottom:4px;">
                            💬 Observaciones:
                          </div>
                          <div>%s</div>
                        </td>
                      </tr>
                    </table>

                    <!-- Botones -->
                    <table width="100%%" cellpadding="0" cellspacing="0" border="0" style="margin-bottom:12px;">
                      <tr>
                        <td width="48%%" align="center" style="padding-right:8px;">
                          <a href="%s" style="display:block; background-color:#1e4e8c; color:#ffffff; text-decoration:none; padding:12px 16px; border-radius:5px; font-weight:bold; font-size:14px;">
                            ✓  Aceptar invitación
                          </a>
                        </td>
                        <td width="48%%" align="center" style="padding-left:8px;">
                          <a href="%s" style="display:block; background-color:#ffffff; color:#1e4e8c; border:1px solid #9ca3af; text-decoration:none; padding:12px 16px; border-radius:5px; font-weight:bold; font-size:14px;">
                            ✕  Rechazar invitación
                          </a>
                        </td>
                      </tr>
                    </table>

                    <p style="margin:14px 0 0 0; text-align:center; font-size:12px; color:#6b7280;">
                      Código de invitación: <strong>%s</strong>
                    </p>
                  </td>
                </tr>

                <!-- Pie -->
                <tr>
                  <td style="padding:0 32px 24px 32px; text-align:center; font-size:12px; color:#6b7280; line-height:1.5;">
                    Si tienes cualquier duda, puedes contactar con el organizador del evento.<br>
                    Gestor de Eventos Privados
                  </td>
                </tr>
              </table>
            </body>
            </html>
            """.formatted(
                escapeHtml(fechaConfirmacion),
                escapeHtml(nombreEvento),
                escapeHtml(fechaEvento),
                escapeHtml(horaEvento),
                escapeHtml(ubicacion),
                escapeHtml(observaciones),
                urlAceptar,
                urlRechazar,
                escapeHtml(codigo)
        );

        helper.setText(html, true);
        mailSender.send(mensaje);
    }

    private String escapeHtml(String texto) {
        if (texto == null) return "";

        return texto
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }

    public void eliminarEvento(Long id) {

        Evento evento = eventoRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Evento no encontrado")
                );

        eventoRepository.delete(evento);
    }
}