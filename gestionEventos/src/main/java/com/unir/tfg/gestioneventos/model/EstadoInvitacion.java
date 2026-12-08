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