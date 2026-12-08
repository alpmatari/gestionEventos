/*
 * Portal de Gestión de Eventos
 *
 * Proyecto desarrollado como parte del Trabajo de Fin de Estudios (TFE)
 * del Grado en Ingeniería Informática de la
 * Universidad Internacional de La Rioja (UNIR).
 *
 * Licencia: MIT
 */
package com.unir.tfg.gestioneventos.model;

public enum EstadoInvitacion {
    ACEPTADA("Aceptada"),
    RECHAZADA("Rechazada"),
    PENDIENTE("Pendiente");

    private final String etiqueta;

    EstadoInvitacion(String etiqueta) {
        this.etiqueta = etiqueta;
    }
}