package com.fplumara.dam1.cultural.service.impl;

import com.fplumara.dam1.cultural.dto.ReservaFormDTO;
import com.fplumara.dam1.cultural.exception.ConflictoReservaException;
import com.fplumara.dam1.cultural.exception.RecursoNoEncontradoException;
import com.fplumara.dam1.cultural.exception.ReglaNegocioException;
import com.fplumara.dam1.cultural.model.Actividad;
import com.fplumara.dam1.cultural.model.Espacio;
import com.fplumara.dam1.cultural.model.EstadoReserva;
import com.fplumara.dam1.cultural.model.Reserva;
import com.fplumara.dam1.cultural.repository.ActividadRepository;
import com.fplumara.dam1.cultural.repository.EspacioRepository;
import com.fplumara.dam1.cultural.repository.ReservaRepository;
import com.fplumara.dam1.cultural.service.ReservaService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReservaServiceImpl implements ReservaService {

    private final ReservaRepository reservaRepository;
    private final EspacioRepository espacioRepository;
    private final ActividadRepository actividadRepository;



    @Override
    public List<Reserva> listar(EstadoReserva estado, LocalDate fecha) {
        // Aquí ocurre la traducción:
        // Si estado es un objeto (ej. PENDIENTE), extraemos su nombre ("PENDIENTE")
        // Si estado es null, enviamos null al repositorio
        String estadoString = (estado != null) ? estado.name() : null;
        return reservaRepository.findAll(estadoString, fecha);
    }

    @Override
    public Reserva buscarPorId(Long id) {
        return reservaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("La reserva indicada no existe"));
    }

    @Override
    public List<Espacio> listarEspacioDisponibles() {
        return espacioRepository.findDisponible();
    }

    @Override
    public List<Actividad> listarActividades() {
        return actividadRepository.findAll();
    }

    @Override
    public void crear(ReservaFormDTO form) {
        // Validamos que los campos obligatorios de hora no sean nulos
        if (form.getHoraInicio() == null || form.getHoraFin() == null) {
            throw new ReglaNegocioException("Debes indicar las dos horas");
        }

        // Validamos que el rango horario tenga sentido lógico
        if (!form.getHoraFin().isAfter(form.getHoraInicio())) {
            throw new ReglaNegocioException(
                    "La hora de finalización debe ser posterior a la de inicio"
            );
        }

        // Buscamos el espacio solicitado; si no existe, error 404 lógico
        Espacio espacio = espacioRepository.findById(form.getEspacioId())
                .orElseThrow(() -> new RecursoNoEncontradoException("El espacio seleccionado no existe"));

        // Verificamos si el espacio está marcado como disponible
        if (!Boolean.TRUE.equals(espacio.getDisponible())) {
            throw new ReglaNegocioException("El espacio seleccionado no está disponible");
        }

        // Verificamos que la cantidad de personas no exceda la capacidad
        if (form.getAsistentesPrevistos() > espacio.getAforo()) {
            throw new ReglaNegocioException(
                    "El número de asistentes supera el aforo del espacio"
            );
        }

        // Buscamos la actividad; si no existe, error 404 lógico
        Actividad actividad = actividadRepository.findById(form.getActividadId())
                .orElseThrow(() -> new RecursoNoEncontradoException("La actividad seleccionada no existe"));

        // Creamos la instancia de reserva y mapeamos los datos del formulario (DTO)
        Reserva reserva = new Reserva();
        reserva.setTitulo(form.getTitulo().trim());
        reserva.setFecha(form.getFecha());
        reserva.setHoraInicio(form.getHoraInicio());
        reserva.setHoraFin(form.getHoraFin());
        reserva.setAsistentesPrevistos(form.getAsistentesPrevistos());
        reserva.setObservaciones(form.getObservaciones());
        reserva.setEstado(EstadoReserva.valueOf("PENDIENTE"));
        reserva.setEspacio(espacio);
        reserva.setActividad(actividad);

        // Persistimos en base de datos
        reservaRepository.save(reserva);
    }

    @Override
    public void confirmar(Long id) {
        // Buscamos la reserva para confirmar su existencia actual
        Reserva reserva = buscarPorId(id);
        // Validamos que el estado actual permita una confirmación
        if (!"PENDIENTE".equals(reserva.getEstado())) {
            throw new ReglaNegocioException(
                    "Solo se pueden confirmar reservas pendientes"
            );
        }
        // Verificamos si existe otra reserva confirmada en ese hueco horario (regla crítica)
        boolean hayConflicto = reservaRepository.existeSolapamiento(
                reserva.getId(),
                reserva.getEspacio().getId(),
                reserva.getFecha(),
                reserva.getHoraInicio(),
                reserva.getHoraFin()
        );

        if (hayConflicto) {
            throw new ConflictoReservaException(
                    "No se puede confirmar: existe otra reserva confirmada " +
                            "para el mismo espacio y horario"
            );
        }
        // Ejecutamos la actualización del estado a CONFIRMADA
        reservaRepository.updateEstado(id, "CONFIRMADA");
    }

    @Override
    public void cancelar(Long id) {
        // Buscamos la reserva
        Reserva reserva = buscarPorId(id);

        // Validamos que no esté ya cancelada para evitar procesos redundantes
        if ("CANCELADA".equals(reserva.getEstado())) {
            throw new ReglaNegocioException("La reserva ya está cancelada");
        }

        // Actualizamos estado a CANCELADA
        reservaRepository.updateEstado(id, "CANCELADA");
    }
}
