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

import com.unir.tfg.gestioneventos.model.Evento;
import com.unir.tfg.gestioneventos.model.Invitado;
import com.unir.tfg.gestioneventos.repository.InvitadoRepository;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.web.util.UriComponentsBuilder;
import org.springframework.web.util.HtmlUtils;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
public class EmailService {

    private final JavaMailSender mailSender;
    private final InvitadoRepository invitadoRepository;

    @Value("${spring.mail.username}")
    private String remitente;

    @Value("${app.url}")
    private String urlAplicacion;

    public EmailService(JavaMailSender mailSender, InvitadoRepository invitadoRepository) {
        this.mailSender = mailSender;
        this.invitadoRepository = invitadoRepository;
    }

    public void enviarCodigoVerificacion(String email, String codigo)
            throws MessagingException {

        String html = construirCorreo(codigo);

        MimeMessage mensaje = mailSender.createMimeMessage();

        MimeMessageHelper helper = new MimeMessageHelper(mensaje, true, StandardCharsets.UTF_8.name());
        helper.setFrom(remitente);
        helper.setTo(email);
        helper.setSubject("Verifique su correo electrónico");
        helper.setText(html, true);

        mailSender.send(mensaje);
    }

    public void enviarInvitacion(Evento evento, Invitado invitado)
            throws MessagingException {

        String urlAceptar = construirUrlRespuesta(invitado.getTokenRespuesta(), "ACEPTADA");
        String urlRechazar = construirUrlRespuesta(invitado.getTokenRespuesta(), "RECHAZADA");

        String fecha = evento.getFecha().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        String hora = evento.getHora().format(DateTimeFormatter.ofPattern("HH:mm"));

        String html = construirCorreo(evento, invitado, fecha, hora, urlAceptar, urlRechazar);

        MimeMessage mensaje = mailSender.createMimeMessage();

        MimeMessageHelper helper = new MimeMessageHelper(mensaje, true, StandardCharsets.UTF_8.name());

        helper.setFrom(remitente);
        helper.setTo(invitado.getEmail());
        helper.setSubject("Invitación: " + evento.getTitulo());
        helper.setText(html, true);

        mailSender.send(mensaje);

        invitado.setFechaEnvio(LocalDateTime.now());
        invitadoRepository.save(invitado);
    }

    private String construirUrlRespuesta(String token, String respuesta) {

        return UriComponentsBuilder
                .fromUriString(urlAplicacion)
                .path("/eventos/responder/{token}")
                .queryParam("respuesta", respuesta)
                .buildAndExpand(token)
                .toUriString();
    }

    private String construirCorreo(String codigo) {

        return """
                <!DOCTYPE html>
                <html lang="es">
                <head>
                    <meta charset="UTF-8">
                </head>
                <body style="margin:0; padding:30px; background-color:#f4f6f9;
                             font-family:Arial,sans-serif; color:#333;">

                    <div style="max-width:600px; margin:auto; background:#ffffff;
                                border-radius:10px; overflow:hidden;">

                        <div style="background:linear-gradient(135deg,#173d70,#24558e);
                                    padding:30px; text-align:center; color:white;">
                            <h1 style="margin:0;">¡Bienvenido!</h1>
                        </div>

                        <div style="padding:30px;">

                            <p>Hola:</p>

                            <p>
                                Le enviamos el código de verificación de su dirección de correo:
                            </p>

                            <h2 style="color:#173d70;">%s</h2>

                            <p style="font-size:13px; color:#777;">
                                Gracias.
                            </p>

                        </div>

                        <div style="background:#f4f6f9; padding:15px; text-align:center; font-size:12px; color:#777;">
                            Gestor de Eventos
                        </div>

                    </div>
                </body>
                </html>
                """.formatted(
                HtmlUtils.htmlEscape(codigo)
        );
    }

    private String construirCorreo(
            Evento evento,
            Invitado invitado,
            String fecha,
            String hora,
            String urlAceptar,
            String urlRechazar) {

        return """
                <!DOCTYPE html>
                <html lang="es">
                <head>
                    <meta charset="UTF-8">
                </head>
                <body style="margin:0; padding:30px; background-color:#f4f6f9;
                             font-family:Arial,sans-serif; color:#333;">

                    <div style="max-width:600px; margin:auto; background:#ffffff;
                                border-radius:10px; overflow:hidden;">

                        <div style="background:linear-gradient(135deg,#173d70,#24558e);
                                    padding:30px; text-align:center; color:white;">
                            <h1 style="margin:0;">¡Estás invitado!</h1>
                        </div>

                        <div style="padding:30px;">

                            <p>Hola %s %s:</p>

                            <p>
                                Tenemos el placer de invitarte al siguiente evento:
                            </p>

                            <h2 style="color:#173d70;">%s</h2>

                            <p><strong>Fecha:</strong> %s</p>
                            <p><strong>Hora:</strong> %s</p>
                            <p><strong>Ubicación:</strong> %s</p>
                            <p><strong>Observaciones:</strong> %s</p>

                            <p>
                                Para confirmar tu asistencia, selecciona una de
                                las siguientes opciones:
                            </p>

                            <div style="text-align:center; margin:30px 0;">

                                <a href="%s"
                                   style="display:inline-block; padding:13px 25px;
                                          background:#198754; color:white;
                                          text-decoration:none; border-radius:5px;
                                          margin:5px;">
                                    Aceptar invitación
                                </a>

                                <a href="%s"
                                   style="display:inline-block; padding:13px 25px;
                                          background:#dc3545; color:white;
                                          text-decoration:none; border-radius:5px;
                                          margin:5px;">
                                    Rechazar invitación
                                </a>

                            </div>

                            <p style="font-size:13px; color:#777;">
                                Gracias por tu respuesta.
                            </p>

                        </div>

                        <div style="background:#f4f6f9; padding:15px;
                                    text-align:center; font-size:12px; color:#777;">
                            Gestor de Eventos
                        </div>

                    </div>
                </body>
                </html>
                """.formatted(
                HtmlUtils.htmlEscape(invitado.getNombre()),
                HtmlUtils.htmlEscape(invitado.getApellidos()),
                HtmlUtils.htmlEscape(evento.getTitulo()),
                fecha,
                hora,
                HtmlUtils.htmlEscape(evento.getUbicacion()),
                HtmlUtils.htmlEscape(evento.getObservaciones()),
                HtmlUtils.htmlEscape(urlAceptar),
                HtmlUtils.htmlEscape(urlRechazar)
        );
    }
}
