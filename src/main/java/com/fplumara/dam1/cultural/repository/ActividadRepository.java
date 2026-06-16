package com.fplumara.dam1.cultural.repository;

import com.fplumara.dam1.cultural.model.Actividad;

import java.util.List;
import java.util.Optional;

public interface ActividadRepository {


    // Necesario para el formulario de reserva (llenar el desplegable)
    List<Actividad> findAll();

    // Necesario para la vista de detalle (mostrar datos de la actividad)
    Optional<Actividad> findById(Long id);

}
