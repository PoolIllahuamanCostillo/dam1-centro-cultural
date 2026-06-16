package com.fplumara.dam1.cultural.service;

import com.fplumara.dam1.cultural.dto.ReservaFormDTO;
import com.fplumara.dam1.cultural.model.Actividad;
import com.fplumara.dam1.cultural.model.Espacio;
import com.fplumara.dam1.cultural.model.EstadoReserva;
import com.fplumara.dam1.cultural.model.Reserva;

import java.time.LocalDate;
import java.util.List;

public interface ReservaService {

    List<Reserva> listar (EstadoReserva estado, LocalDate fecha);
    Reserva buscarPorId(Long id);
    List<Espacio> listarEspacioDisponibles();
    List<Actividad> listarActividades();

    void crear(ReservaFormDTO form);
    void confirmar(Long id);
    void cancelar(Long id);
}
