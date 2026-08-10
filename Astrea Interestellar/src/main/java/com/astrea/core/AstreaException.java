package com.astrea.core;

/**
 * Excepción base checked para la jerarquía de errores del sistema Astrea Interstellar.
 */
public class AstreaException extends Exception {
    
    public AstreaException(String mensaje) {
        super(mensaje);
    }

    public AstreaException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
