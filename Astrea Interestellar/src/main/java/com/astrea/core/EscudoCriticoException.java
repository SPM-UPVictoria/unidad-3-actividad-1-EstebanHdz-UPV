package com.astrea.core;

/**
 * Excepción lanzada si la integridad del escudo defensivo cae a niveles críticos (<= 0.0)
 * o si se intenta operar defensivamente estando inhabilitado.
 */
public class EscudoCriticoException extends AstreaException {

    public EscudoCriticoException(String mensaje) {
        super(mensaje);
    }
}
