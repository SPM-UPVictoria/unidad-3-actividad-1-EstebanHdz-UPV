package com.astrea.core;

import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

public class NaveTest {

    private NaveCarga naveCargaNormal;
    private NaveCarga naveCargaSobrecargada;
    private NaveExploracion naveExploracion;

    @Before
    public void setUp() throws AstreaException {
        // Nave de Carga Estándar: Combustible 100/200, Carga 40/100 (<= 50%)
        naveCargaNormal = new NaveCarga("NC-001", "Titan Freighter", 100.0, 200.0, 40.0, 100.0);

        // Nave de Carga Sobrecargada: Combustible 100/200, Carga 60/100 (> 50%)
        naveCargaSobrecargada = new NaveCarga("NC-002", "Atlas Heavy", 100.0, 200.0, 60.0, 100.0);

        // Nave de Exploración: Combustible 100/150
        naveExploracion = new NaveExploracion("NX-909", "Voyager III", 100.0, 150.0);
    }
    
    // 1. HAPPY PATHS

    @Test
    public void testHappyPathCreacionNaveCarga() {
        assertNotNull(naveCargaNormal);
        assertEquals("NC-001", naveCargaNormal.getMatricula());
        assertEquals("Titan Freighter", naveCargaNormal.getModelo());
        assertEquals(100.0, naveCargaNormal.getCombustible(), 0.001);
        assertEquals(200.0, naveCargaNormal.getCapacidadCombustible(), 0.001);
        assertEquals(40.0, naveCargaNormal.getCargaActual(), 0.001);
        assertEquals(100.0, naveCargaNormal.getCargaMaxima(), 0.001);
    }

    @Test
    public void testHappyPathCreacionNaveExploracion() {
        assertNotNull(naveExploracion);
        assertEquals("NX-909", naveExploracion.getMatricula());
        assertEquals(100.0, naveExploracion.getIntegridadEscudo(), 0.001);
        assertTrue(naveExploracion.isHiperviajeListo());
    }

    @Test
    public void testHappyPathRepostarCombustibleValido() throws AstreaException {
        // Tenía 100.0, repostamos 50.0 -> Total 150.0 <= 200.0
        naveCargaNormal.repostarCombustible(50.0);
        assertEquals(150.0, naveCargaNormal.getCombustible(), 0.001);
    }

    @Test
    public void testHappyPathViajeEstandarNaveCarga() throws AstreaException {
        // Carga 40/100 (<= 50%): consumo es 1.5 unidades/AL.
        // Viaje de 10 AL -> Consumo = 15.0 u. Combustible restante: 100.0 - 15.0 = 85.0 u.
        naveCargaNormal.viajar(10.0);
        assertEquals(85.0, naveCargaNormal.getCombustible(), 0.001);
    }

    @Test
    public void testHappyPathViajeNaveExploracion() throws AstreaException {
        // Consumo estándar exploración: 0.8 unidades/AL.
        // Viaje de 10 AL -> Consumo = 8.0 u. Combustible restante: 100.0 - 8.0 = 92.0 u.
        naveExploracion.viajar(10.0);
        assertEquals(92.0, naveExploracion.getCombustible(), 0.001);
    }

    @Test
    public void testHappyPathHiperviajeNaveExploracion() throws AstreaException {
        // Factor Warp estándar (5.0 <= 9.0). Consumo instantáneo: 50.0 u.
        naveExploracion.activarHiperviaje(5.0);
        assertEquals(50.0, naveExploracion.getCombustible(), 0.001);
        assertTrue(naveExploracion.isHiperviajeListo());
    }

    // 2. EDGE CASES

    @Test
    public void testEdgeCaseSobrecargaNaveCargaDuplicaConsumo() throws AstreaException {
        // Carga 60/100 (> 50%): consumo se duplica a 3.0 unidades/AL due to mass inertia.
        // Viaje de 10 AL -> Consumo = 30.0 u. Combustible restante: 100.0 - 30.0 = 70.0 u.
        naveCargaSobrecargada.viajar(10.0);
        assertEquals(70.0, naveCargaSobrecargada.getCombustible(), 0.001);
    }

    @Test
    public void testEdgeCaseHiperviajeWarpExtremoExitoso() throws AstreaException {
        // Factor Warp extremo 9.5 (> 9.0). Inyectamos probabilidad de 0.50 (>= 0.30 -> Éxito)
        naveExploracion.setGeneradorProbabilidad(() -> 0.50);
        naveExploracion.activarHiperviaje(9.5);
        assertEquals(50.0, naveExploracion.getCombustible(), 0.001);
        assertTrue(naveExploracion.isHiperviajeListo());
    }

    @Test
    public void testEdgeCaseHiperviajeWarpExtremoFallaProbabilistica() {
        // Factor Warp extremo 9.8 (> 9.0). Inyectamos probabilidad de 0.10 (< 0.30 -> Falla)
        naveExploracion.setGeneradorProbabilidad(() -> 0.10);
        try {
            naveExploracion.activarHiperviaje(9.8);
            fail("Se esperaba FallaSistemasException al colapsar el núcleo FTL");
        } catch (FallaSistemasException e) {
            // Verificación del estado dañado del sistema
            assertFalse("Los capacitores FTL debieron quedar deshabilitados", naveExploracion.isHiperviajeListo());
        } catch (AstreaException e) {
            fail("Se esperaba FallaSistemasException pero se capturó otro tipo de AstreaException");
        }
    }


    // 3. NEGATIVE PATHS

    @Test
    public void testNegativePathViajeCombustibleInsuficienteMantieneAtomicidad() {
        // Combustible inicial: 100.0 u.
        // Requerido para 100 AL en NaveCarga (1.5 u/AL) = 150.0 u.
        double combustibleInicial = naveCargaNormal.getCombustible();
        try {
            naveCargaNormal.viajar(100.0);
            fail("Debería lanzar CombustibleInsuficienteException");
        } catch (CombustibleInsuficienteException e) {
            // Principio de Atomicidad: El nivel de combustible DEBE permanecer intacto
            assertEquals("El saldo de combustible sufrió alteración inapropiada",
                         combustibleInicial, naveCargaNormal.getCombustible(), 0.001);
        } catch (AstreaException e) {
            fail("Tipo de excepción inesperado: " + e.getClass().getName());
        }
    }

    @Test
    public void testNegativePathRepostajeExcedeCapacidad() {
        // Capacidad: 200.0, Combustible actual: 100.0.
        // Intentar repostar 150.0 excede la capacidad por 50.0 u.
        double combustibleInicial = naveCargaNormal.getCombustible();
        try {
            naveCargaNormal.repostarCombustible(150.0);
            fail("Debería haber rechazado el repostaje que excede la capacidad máxima");
        } catch (AstreaException e) {
            assertEquals("El combustible cambió a pesar de violar los límites de capacidad",
                         combustibleInicial, naveCargaNormal.getCombustible(), 0.001);
        }
    }

    @Test
    public void testNegativePathRecibirImpactoEscudoCritico() {
        // Escudo inicial: 100.0 u.
        // Impacto de 120.0 u -> reduce el escudo a 0.0 y lanza EscudoCriticoException.
        try {
            naveExploracion.recibirImpacto(120.0);
            fail("Se esperaba EscudoCriticoException tras un impacto destructivo");
        } catch (EscudoCriticoException e) {
            assertEquals(0.0, naveExploracion.getIntegridadEscudo(), 0.001);
        }
    }
}
