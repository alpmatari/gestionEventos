/*
 * Portal de Gestión de Eventos
 *
 * Proyecto desarrollado como parte del Trabajo de Fin de Estudios (TFE)
 * del Grado en Ingeniería Informática de la
 * Universidad Internacional de La Rioja (UNIR).
 *
 * Licencia: MIT
 */
package com.unir.tfg.gestioneventos.repository;

import com.unir.tfg.gestioneventos.model.Organizador;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrganizadorRepository extends JpaRepository<Organizador, Long> {

    Organizador findByEmail(String email);

    default Organizador insertarPorEmail(String email) {
        Organizador organizador = new Organizador();
        organizador.setEmail(email);
        return save(organizador);
    }

}