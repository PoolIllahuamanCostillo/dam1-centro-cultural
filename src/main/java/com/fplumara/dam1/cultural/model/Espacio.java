package com.fplumara.dam1.cultural.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class Espacio {
    private Long id;
    private String nombre;
    private String ubicacion;
    private Integer aforo;
    private TipoEspacio tipo;
    private Boolean disponible;

}
