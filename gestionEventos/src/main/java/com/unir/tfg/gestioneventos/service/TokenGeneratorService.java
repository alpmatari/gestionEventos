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

import org.springframework.stereotype.Service;

import java.security.SecureRandom;

@Service
public class TokenGeneratorService {

    private static final String CARACTERES = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";

    private static final SecureRandom RANDOM = new SecureRandom();

    public static String generarToken() {

        StringBuilder token = new StringBuilder(50);

        for (int i = 0; i < 50; i++) {
            int posicion = RANDOM.nextInt(CARACTERES.length());
            token.append(CARACTERES.charAt(posicion));
        }

        return token.toString();
    }
}
