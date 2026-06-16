package com.fplumara.dam1.cultural.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalTime;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class ReservaFormDTO {

    @NotBlank(message = "El titulo es obligatorio")
    private String titulo;


    @NotNull(message = "Debes seleccionar una fecha")
    private LocalDate fecha;

    @NotNull(message = "Debes indicar la hora de inicio")
    private LocalTime horaInicio;

    @NotNull(message = "Debes indicar la hora de finalización")
    private LocalTime horaFin;

    @NotNull(message = "Debes indicar el número de asistentes")
    @Positive(message = "El número de asistentes debe ser mayor que cero")
    private Integer asistentesPrevistos;

    private String observaciones;

    @NotNull(message = "Debes seleccionar un espacio")
    private Long espacioId;

    @NotNull(message = "Debes seleccionar una actividad")
    private Long actividadId;
}
