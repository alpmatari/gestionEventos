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

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;

@Service
public class VerificacionEmailService {

    private static final String CARACTERES = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final int LONGITUD_CODIGO = 5;
    private static final SecureRandom RANDOM = new SecureRandom();

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username:no-reply@gestoreventos.local}")
    private String remitente;

    public VerificacionEmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public String generarCodigoAlfanumerico() {
        StringBuilder sb = new StringBuilder(LONGITUD_CODIGO);
        for (int i = 0; i < LONGITUD_CODIGO; i++) {
            int indice = RANDOM.nextInt(CARACTERES.length());
            sb.append(CARACTERES.charAt(indice));
        }
        return sb.toString();
    }

}