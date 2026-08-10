package com.astrea.core;

/**
 * Contrato operativo para naves espaciales equipadas con motores de hiperviaje a velocidad de la luz (FTL).
 */
public interface Propulsable {
    
    /**
     * Activa el motor de hiperviaje FTL aplicando el factor Warp especificado.
     * 
     * @param factorWarp Factor de velocidad de curvatura/warp.
     * @throws FallaSistemasException Si ocurre una falla en el núcleo FTL durante la aceleración.
     * @throws CombustibleInsuficienteException Si el nivel de combustible no cubre el consumo del hiperviaje.
     */
    void activarHiperviaje(double factorWarp) throws FallaSistemasException, CombustibleInsuficienteException;
}
