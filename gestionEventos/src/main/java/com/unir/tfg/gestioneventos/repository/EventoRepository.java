package com.unir.tfg.gestioneventos.repository;

import com.unir.tfg.gestioneventos.model.Evento;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EventoRepository extends JpaRepository<Evento, Long> {

    List<Evento> findByOrganizadorIdOrderByFechaAscHoraAsc(Long organizadorId);

}