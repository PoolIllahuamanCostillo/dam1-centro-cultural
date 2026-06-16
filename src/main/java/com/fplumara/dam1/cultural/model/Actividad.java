package com.fplumara.dam1.cultural.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class Actividad {
    private Long id;
    private String nombre;
    private String responsable;
    private String emailContacto;
    private CategoriaActividad categoria;
}
