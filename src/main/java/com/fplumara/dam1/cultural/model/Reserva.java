package com.fplumara.dam1.cultural.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalTime;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class Reserva {
    private Long id;
    private String titulo;
    private LocalDate fecha;
    private LocalTime horaInicio;
    private LocalTime horaFin;
    private Integer asistentesPrevistos;
    private EstadoReserva estado;
    private String observaciones;
    private Espacio espacio;
    private Actividad actividad;

}
