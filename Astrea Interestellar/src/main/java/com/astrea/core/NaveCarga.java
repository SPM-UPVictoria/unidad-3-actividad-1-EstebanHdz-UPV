package com.astrea.core;

/**
 * Especialización de nave espacial diseñada para el transporte masivo de mercancías y recursos.
 */
public class NaveCarga extends NaveEspacial {

    private double cargaActual;
    private double cargaMaxima;

    public NaveCarga(String matricula, String modelo, double combustibleInicial, double capacidadCombustible,
                     double cargaActual, double cargaMaxima) throws AstreaException {
        super(matricula, modelo, combustibleInicial, capacidadCombustible);

        if (cargaMaxima <= 0) {
            throw new AstreaException("La carga máxima debe ser estrictamente positiva (> 0).");
        }
        if (cargaActual < 0) {
            throw new AstreaException("La carga actual no puede ser negativa.");
        }
        if (cargaActual > cargaMaxima) {
            throw new AstreaException("La carga actual (" + cargaActual + ") no puede superar la carga máxima (" + cargaMaxima + ").");
        }

        this.cargaActual = cargaActual;
        this.cargaMaxima = cargaMaxima;
    }

    @Override
    public void viajar(double distanciaAniosLuz) throws CombustibleInsuficienteException, AstreaException {
        if (distanciaAniosLuz <= 0) {
            throw new AstreaException("La distancia a recorrer debe ser mayor a cero años luz.");
        }

        // Tasa de consumo: 1.5 por defecto, 3.0 si la carga excede el 50% de la máxima
        double consumoPorAnioLuz = 1.5;
        if (cargaActual > (cargaMaxima * 0.5)) {
            consumoPorAnioLuz = 3.0;
        }

        double combustibleRequerido = distanciaAniosLuz * consumoPorAnioLuz;

        // Garantía de Atomicidad: si no alcanza, lanzamos la excepción sin modificar el estado
        if (this.combustible < combustibleRequerido) {
            throw new CombustibleInsuficienteException(
                "Combustible insuficiente para viajar " + distanciaAniosLuz + " AL. Requerido: " + 
                combustibleRequerido + ", Disponible: " + this.combustible
            );
        }

        this.combustible -= combustibleRequerido;
    }

    public double getCargaActual() {
        return cargaActual;
    }

    public void setCargaActual(double cargaActual) throws AstreaException {
        if (cargaActual < 0) {
            throw new AstreaException("La carga actual no puede ser negativa.");
        }
        if (cargaActual > cargaMaxima) {
            throw new AstreaException("La carga no puede exceder la capacidad máxima de " + cargaMaxima);
        }
        this.cargaActual = cargaActual;
    }

    public double getCargaMaxima() {
        return cargaMaxima;
    }
}
