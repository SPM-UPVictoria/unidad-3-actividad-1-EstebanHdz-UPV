package com.astrea.core;

import java.util.Random;
import java.util.function.DoubleSupplier;

/**
 * Nave de exploración ligera de largo alcance equipada con capacitores FTL e integración defensiva.
 */
public class NaveExploracion extends NaveEspacial implements Propulsable, Defendible {

    private double integridadEscudo;
    private boolean hiperviajeListo;
    private DoubleSupplier generadorProbabilidad;

    public NaveExploracion(String matricula, String modelo, double combustibleInicial, double capacidadCombustible) throws AstreaException {
        this(matricula, modelo, combustibleInicial, capacidadCombustible, () -> new Random().nextDouble());
    }

    /**
     * Constructor secundario útil para inyección de dependencias o pruebas unitarias deterministas.
     */
    public NaveExploracion(String matricula, String modelo, double combustibleInicial, double capacidadCombustible,
                           DoubleSupplier generadorProbabilidad) throws AstreaException {
        super(matricula, modelo, combustibleInicial, capacidadCombustible);
        this.integridadEscudo = 100.0;
        this.hiperviajeListo = true;
        this.generadorProbabilidad = (generadorProbabilidad != null) ? generadorProbabilidad : () -> new Random().nextDouble();
    }

    @Override
    public void viajar(double distanciaAniosLuz) throws CombustibleInsuficienteException, AstreaException {
        if (distanciaAniosLuz <= 0) {
            throw new AstreaException("La distancia a recorrer debe ser mayor a cero años luz.");
        }

        double consumoEstandar = 0.8;
        double combustibleRequerido = distanciaAniosLuz * consumoEstandar;

        // Atomicidad de estado
        if (this.combustible < combustibleRequerido) {
            throw new CombustibleInsuficienteException(
                "Combustible insuficiente para viaje de exploración de " + distanciaAniosLuz + " AL. Requerido: " + 
                combustibleRequerido + ", Disponible: " + this.combustible
            );
        }

        this.combustible -= combustibleRequerido;
    }

    @Override
    public void activarHiperviaje(double factorWarp) throws FallaSistemasException, CombustibleInsuficienteException {
        if (factorWarp <= 0) {
            throw new CombustibleInsuficienteException("El factor Warp debe ser mayor a cero.");
        }

        double consumoHiperviaje = 50.0;

        // Si el combustible es inferior a 50.0, lanza CombustibleInsuficienteException sin alterar el estado
        if (this.combustible < consumoHiperviaje) {
            throw new CombustibleInsuficienteException(
                "Combustible insuficiente para salto hiperespacial FTL. Requerido: 50.0, Disponible: " + this.combustible
            );
        }

        // Simulación probabilística si factorWarp > 9.0 (30% de probabilidad de falla)
        if (factorWarp > 9.0) {
            double prob = generadorProbabilidad.getAsDouble();
            if (prob < 0.30) {
                this.hiperviajeListo = false;
                throw new FallaSistemasException(
                    "¡FALLA CRÍTICA DE SISTEMAS! El núcleo de salto FTL colapsó con factor Warp extremo (" + factorWarp + ")."
                );
            }
        }

        // Si la verificación fue exitosa, consume el combustible
        this.combustible -= consumoHiperviaje;
    }

    @Override
    public void recibirImpacto(double potenciaDano) throws EscudoCriticoException {
        if (potenciaDano <= 0) {
            return;
        }

        if (this.integridadEscudo <= 0.0) {
            throw new EscudoCriticoException("Los escudos ya se encuentran totalmente inhabilitados (0.0%).");
        }

        this.integridadEscudo -= potenciaDano;

        if (this.integridadEscudo <= 0.0) {
            this.integridadEscudo = 0.0;
            throw new EscudoCriticoException("¡ALERTA CRÍTICA! Los escudos han colapsado a 0.0 tras absorber el impacto.");
        }
    }

    public double getIntegridadEscudo() {
        return integridadEscudo;
    }

    public boolean isHiperviajeListo() {
        return hiperviajeListo;
    }

    public void setHiperviajeListo(boolean hiperviajeListo) {
        this.hiperviajeListo = hiperviajeListo;
    }

    public void setGeneradorProbabilidad(DoubleSupplier generadorProbabilidad) {
        this.generadorProbabilidad = generadorProbabilidad;
    }
}
