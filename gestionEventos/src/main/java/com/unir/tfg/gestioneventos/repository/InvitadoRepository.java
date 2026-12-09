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

import com.unir.tfg.gestioneventos.enums.EstadoInvitacion;
import com.unir.tfg.gestioneventos.model.Invitado;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface InvitadoRepository extends JpaRepository<Invitado, Long> {

    List<Invitado> findByEventoIdOrderByNombreAsc(Long eventoId);

    List<Invitado> findByEventoIdAndAsistenciaOrderByNombreAsc(Long eventoId, String asistencia);

    Optional<Invitado> findByTokenRespuesta(String token);
}