package com.astrea.core;

/**
 * Contrato operativo para naves espaciales equipadas con sistemas de defensa activa o escudos térmicos/cinéticos.
 */
public interface Defendible {

    /**
     * Procesa un impacto hostil o ambiental en los sistemas de protección de la nave.
     * 
     * @param potenciaDano Cantidad de daño absorbida por los escudos.
     * @throws EscudoCriticoException Si el daño reduce la integridad del escudo a un nivel crítico (<= 0.0).
     */
    void recibirImpacto(double potenciaDano) throws EscudoCriticoException;
}
