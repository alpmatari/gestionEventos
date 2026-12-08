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

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.ArrayList;
import java.util.List;

@ToString
@Setter
@Getter
@Entity
@Table(name = "ORGANIZADOR")
public class Organizador {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 255)
    private String email;

    @OneToMany(mappedBy = "organizador", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Evento> eventos = new ArrayList<>();

    public Organizador() {
    }

    public Organizador(String email) {
        this.email = email;
    }

}