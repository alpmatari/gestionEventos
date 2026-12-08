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

import com.unir.tfg.gestioneventos.model.Organizador;
import com.unir.tfg.gestioneventos.repository.OrganizadorRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.concurrent.atomic.AtomicLong;

@Service
public class OrganizadorService {

    private final AtomicLong secuenciaSimulada = new AtomicLong(1L);

    @Autowired
    OrganizadorRepository organizadorRepository;

    public Organizador getOrganizadorByEmail(String email) {
        return organizadorRepository.findByEmail(email);
    }

    public void crearOrganizador(String email){
        organizadorRepository.insertarPorEmail(email);
    }
}