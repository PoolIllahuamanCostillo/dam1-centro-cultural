package com.fplumara.dam1.cultural.exception;


// Se utilizará cuando no exista una reserva,
// un espacio o una actividad.
public class RecursoNoEncontradoException extends RuntimeException {
    public RecursoNoEncontradoException(String message) {
        super(message);
    }
}
