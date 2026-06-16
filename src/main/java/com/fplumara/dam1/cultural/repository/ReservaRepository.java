package com.fplumara.dam1.cultural.repository;

import com.fplumara.dam1.cultural.model.Reserva;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

public interface ReservaRepository {

    // 1. Listar todo (para la agenda de la plantilla reservas-agenda)
    List<Reserva> findAll(String estado, LocalDate fecha);

    // 3. Ver detalle de una reserva
    Optional<Reserva> findById(Long id);

    // 4. Guardar nueva reserva (el int te dice si se insertó)
    int save(Reserva reserva);

    // 5. Cambiar estado (para Confirmar/Cancelar)
    int updateEstado(Long id, String estado);

    boolean existeSolapamiento(
            Long reservaId,
            Long espacioId,
            LocalDate fecha,
            LocalTime horaInicio,
            LocalTime horaFin
    );
}
