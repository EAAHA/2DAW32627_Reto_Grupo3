package com.grupo3.util;

/**
 * Excepción controlada para comunicar incumplimientos de reglas de negocio (RN-01 a RN-11)
 * o validaciones funcionales hacia la interfaz web.
 */
public class ReglaNegocioException extends Exception {

    private static final long serialVersionUID = 1L;

    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}
