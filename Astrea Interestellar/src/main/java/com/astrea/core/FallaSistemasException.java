package com.astrea.core;

/**
 * Excepción lanzada cuando un sistema crítico de la nave (como el núcleo de salto FTL)
 * sufre un fallo en tiempo de ejecución.
 */
public class FallaSistemasException extends AstreaException {

    public FallaSistemasException(String mensaje) {
        super(mensaje);
    }
}
