package com.fplumara.dam1.cultural.exception;

// Se utilizará cuando una operación incumpla una
// regla de la aplicación.
public class ReglaNegocioException extends RuntimeException {
    public ReglaNegocioException(String message) {
        super(message);
    }
}
