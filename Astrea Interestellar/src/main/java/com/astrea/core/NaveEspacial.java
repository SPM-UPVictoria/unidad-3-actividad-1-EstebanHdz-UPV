package com.astrea.core;

/**
 * Plantilla abstracta que define el estado y comportamiento general de toda nave espacial
 * registrada en el hangar de Astrea Interstellar.
 */
public abstract class NaveEspacial {

    protected String matricula;
    protected String modelo;
    protected double combustible;
    protected double capacidadCombustible;

    /**
     * Constructor principal con validación rigurosa de parámetros de entrada.
     * 
     * @param matricula Identificador único de la nave.
     * @param modelo Nombre o serie del modelo.
     * @param combustibleInicial Nivel de combustible al ser entregada.
     * @param capacidadCombustible Límite máximo de capacidad del depósito.
     * @throws AstreaException Si los parámetros son nulos, vacíos, <= 0, o si el combustible inicial excede la capacidad.
     */
    public NaveEspacial(String matricula, String modelo, double combustibleInicial, double capacidadCombustible) throws AstreaException {
        if (matricula == null || matricula.trim().isEmpty()) {
            throw new AstreaException("La matrícula no puede ser nula ni estar vacía.");
        }
        if (modelo == null || modelo.trim().isEmpty()) {
            throw new AstreaException("El modelo no puede ser nulo ni estar vacío.");
        }
        if (capacidadCombustible <= 0) {
            throw new AstreaException("La capacidad máxima de combustible debe ser estrictamente positiva (> 0.0).");
        }
        if (combustibleInicial <= 0) {
            throw new AstreaException("El combustible inicial debe ser estrictamente positivo (> 0.0).");
        }
        if (combustibleInicial > capacidadCombustible) {
            throw new AstreaException("El combustible inicial (" + combustibleInicial + 
                                     ") excede la capacidad máxima del depósito (" + capacidadCombustible + ").");
        }

        this.matricula = matricula.trim();
        this.modelo = modelo.trim();
        this.combustible = combustibleInicial;
        this.capacidadCombustible = capacidadCombustible;
    }

    /**
     * Incrementa el combustible actual de la nave manteniendo el límite de capacidad.
     * 
     * @param cantidad Litros/Unidades de combustible a repostar.
     * @throws AstreaException Si la cantidad es <= 0 o si sobrepasa la capacidad del depósito.
     */
    public void repostarCombustible(double cantidad) throws AstreaException {
        if (cantidad <= 0) {
            throw new AstreaException("La cantidad a repostar debe ser estrictamente positiva.");
        }
        if (this.combustible + cantidad > esteDepositoCapacidad()) {
            throw new AstreaException("El repostaje de " + cantidad + " unidades excedería la capacidad máxima (" + capacidadCombustible + ").");
        }
        this.combustible += cantidad;
    }

    private double esteDepositoCapacidad() {
        return this.capacidadCombustible;
    }

    // Getters de consulta pura
    public String getMatricula() {
        return matricula;
    }

    public String getModelo() {
        return modelo;
    }

    public double getCombustible() {
        return combustible;
    }

    public double getCapacidadCombustible() {
        return capacidadCombustible;
    }

    /**
     * Ejecuta una maniobra de viaje espacial por una distancia medida en años luz.
     * 
     * @param distanciaAniosLuz Distancia de la ruta estelar.
     * @throws CombustibleInsuficienteException Si el combustible actual no cubre el viaje (sin modificar el saldo).
     * @throws AstreaException Si la distancia introducida es inválida (<= 0).
     */
    public abstract void viajar(double distanciaAniosLuz) throws CombustibleInsuficienteException, AstreaException;
}
