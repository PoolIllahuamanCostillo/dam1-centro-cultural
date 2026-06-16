package com.fplumara.dam1.cultural.exception;


// El solapamiento es una de las reglas principales del
// examen, por lo que resulta razonable representarlo
// mediante una excepción específica.
public class ConflictoReservaException extends ReglaNegocioException {
    public ConflictoReservaException(String message) {
        super(message);
    }
}
