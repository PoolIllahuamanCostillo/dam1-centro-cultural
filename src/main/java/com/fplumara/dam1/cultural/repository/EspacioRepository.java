package com.fplumara.dam1.cultural.repository;

import com.fplumara.dam1.cultural.model.Espacio;

import java.util.List;
import java.util.Optional;

public interface EspacioRepository {
    // Te da una lista de todos los espacios disponibles
    List<Espacio> findDisponible();

    // Te busca el id de cada espacio
    Optional<Espacio> findById(Long id);

}
