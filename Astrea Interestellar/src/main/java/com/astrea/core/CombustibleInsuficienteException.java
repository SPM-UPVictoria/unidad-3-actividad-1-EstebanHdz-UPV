package com.astrea.core;

/**
 * Excepción lanzada cuando una nave intenta realizar un viaje o maniobra FTL
 * sin contar con el nivel de combustible mínimo requerido.
 */
public class CombustibleInsuficienteException extends AstreaException {

    public CombustibleInsuficienteException(String mensaje) {
        super(mensaje);
    }
}
