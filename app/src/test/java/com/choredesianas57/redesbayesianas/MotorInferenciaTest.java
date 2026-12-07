package com.choredesianas57.redesbayesianas;

import org.junit.Test;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import static org.junit.Assert.*;

public class MotorInferenciaTest {

    private static final double TOLERANCIA = 1e-9;

    private void agregarBinario(RedBayesiana red, String nombre) {

        NodoBayesiano nodo = new NodoBayesiano(nombre);

        nodo.agregarEstado("Si");
        nodo.agregarEstado("No");

        red.agregarNodo(nodo);
    }

    private void agregarFila(TablaCPT tabla, double probabilidadSi, String... padres) {

        tabla.agregarProbabilidades(Arrays.asList(padres), new double[]{probabilidadSi,1.0 - probabilidadSi});
    }

    private Map<String, String> evidencia(String variable, String estado) {

        Map<String, String> datos = new LinkedHashMap<>();

        datos.put(variable, estado);

        return datos;
    }

    private void comprobarResultado(Map<String, Double> resultado, double esperado) {

        assertEquals(2, resultado.size());

        assertEquals(esperado, resultado.get("Si"), TOLERANCIA);

        assertEquals(1.0 - esperado, resultado.get("No"), TOLERANCIA);

        assertEquals(1.0,resultado.get("Si") + resultado.get("No"), TOLERANCIA);
    }

    private RedBayesiana crearRedABC() {

        RedBayesiana red = new RedBayesiana();

        agregarBinario(red, "A");
        agregarBinario(red, "B");
        agregarBinario(red, "C");

        red.agregarArco("A", "B");
        red.agregarArco("B", "C");

        red.crearCPT("A");
        red.crearCPT("B");
        red.crearCPT("C");

        agregarFila(red.getCPT("A"), 0.30);

        agregarFila(red.getCPT("B"), 0.80, "Si");
        agregarFila(red.getCPT("B"), 0.40, "No");

        agregarFila(red.getCPT("C"), 0.90, "Si");
        agregarFila(red.getCPT("C"), 0.20, "No");

        return red;
    }

    private RedBayesiana crearCadena(int cantidad) {

        RedBayesiana red = new RedBayesiana();

        for (int i = 1; i <= cantidad; i++) {

            agregarBinario(red, "N" + i);
        }

        for (int i = 1; i < cantidad; i++) {

            red.agregarArco("N" + i, "N" + (i + 1));
        }

        red.crearCPT("N1");

        agregarFila(red.getCPT("N1"), 0.30);

        for (int i = 2; i <= cantidad; i++) {

            String nombre = "N" + i;

            red.crearCPT(nombre);

            agregarFila(red.getCPT(nombre), 0.80, "Si");

            agregarFila(red.getCPT(nombre), 0.40, "No");
        }

        return red;
    }

    // VALIDACIONES Y EXCEPCIONES

    // Prueba 1
    @Test(expected = IllegalArgumentException.class)
    public void rechazarRedNula() {

        new MotorInferencia(null);
    }

    // Prueba 2
    @Test(expected = IllegalArgumentException.class)
    public void rechazarConsultaInexistente() {

        MotorInferencia motor = new MotorInferencia(crearRedABC());

        motor.consultar("X");
    }

    // Prueba 3
    @Test(expected = IllegalArgumentException.class)
    public void rechazarEvidenciaNula() {

        MotorInferencia motor = new MotorInferencia(crearRedABC());

        motor.consultar("C", null);
    }

    // Prueba 4
    @Test(expected = IllegalArgumentException.class)
    public void rechazarVariableEvidenciaInexistente() {

        MotorInferencia motor = new MotorInferencia(crearRedABC());

        motor.consultar("C", evidencia("X", "Si"));
    }

    // Prueba 5
    @Test(expected = IllegalArgumentException.class)
    public void rechazarEstadoInvalido() {

        MotorInferencia motor = new MotorInferencia(crearRedABC());

        motor.consultar("C", evidencia("A", "Tal vez"));
    }

    // Prueba 6
    @Test(expected = IllegalStateException.class)
    public void rechazarCPTIncompletas() {

        RedBayesiana red = new RedBayesiana();

        agregarBinario(red, "A");
        agregarBinario(red, "B");
        agregarBinario(red, "C");

        MotorInferencia motor = new MotorInferencia(red);

        motor.consultar("C");
    }

    // CONSULTAS PROBABILISTICAS

    // Prueba 7
    @Test
    public void consultarSinEvidencia() {

        MotorInferencia motor = new MotorInferencia(crearRedABC());

        comprobarResultado(motor.consultar("C"), 0.564);
    }

    // Prueba 8
    @Test
    public void consultarConEvidenciaPositiva() {

        MotorInferencia motor = new MotorInferencia(crearRedABC());

        comprobarResultado(motor.consultar("C", evidencia("A", "Si")),0.76);
    }

    // Prueba 9
    @Test
    public void consultarConEvidenciaNegativa() {

        MotorInferencia motor = new MotorInferencia(crearRedABC());

        comprobarResultado(motor.consultar("C", evidencia("A", "No")),0.48);
    }

    // Prueba 10
    @Test
    public void consultarInferenciaInversa() {

        MotorInferencia motor = new MotorInferencia(crearRedABC());

        comprobarResultado(motor.consultar("A", evidencia("C", "Si")),0.228 / 0.564);
    }

    // Prueba 11
    @Test
    public void consultarMultiplesEvidencias() {

        MotorInferencia motor = new MotorInferencia(crearRedABC());

        Map<String, String> datos = evidencia("A", "Si");

        datos.put("C", "No");

        comprobarResultado(motor.consultar("B", datos),1.0 / 3.0);
    }

    // Prueba 12
    @Test
    public void consultarVariableObservada() {

        MotorInferencia motor = new MotorInferencia(crearRedABC());

        comprobarResultado(motor.consultar("A", evidencia("A", "Si")),1.0);
    }

    // EVIDENCIAS IMPOSIBLES

    // Prueba 13
    @Test(expected = IllegalStateException.class)
    public void rechazarEvidenciaImposible() {

        RedBayesiana red = crearRedABC();

        agregarFila(red.getCPT("A"), 0.0);

        MotorInferencia motor = new MotorInferencia(red);

        motor.consultar("C", evidencia("A", "Si"));
    }

    // Prueba 14
    @Test(expected = IllegalStateException.class)
    public void rechazarConsultaObservadaImposible() {

        RedBayesiana red = crearRedABC();

        agregarFila(red.getCPT("A"), 0.0);

        MotorInferencia motor = new MotorInferencia(red);

        motor.consultar("A", evidencia("A", "Si"));
    }

    // ESTRUCTURAS ESPECIALES

    // Prueba 15
    @Test
    public void consultarNodoConDosPadres() {

        RedBayesiana red = new RedBayesiana();

        agregarBinario(red, "A");
        agregarBinario(red, "B");
        agregarBinario(red, "C");

        red.agregarArco("A", "C");
        red.agregarArco("B", "C");

        red.crearCPT("A");
        red.crearCPT("B");
        red.crearCPT("C");

        agregarFila(red.getCPT("A"), 0.50);
        agregarFila(red.getCPT("B"), 0.50);

        TablaCPT tabla = red.getCPT("C");

        agregarFila(tabla, 0.90, "Si", "Si");
        agregarFila(tabla, 0.50, "Si", "No");
        agregarFila(tabla, 0.30, "No", "Si");
        agregarFila(tabla, 0.10, "No", "No");

        MotorInferencia motor = new MotorInferencia(red);

        comprobarResultado(motor.consultar("A", evidencia("C", "Si")),7.0 / 9.0);
    }

    // Prueba 16
    @Test
    public void consultarRedDesconectada() {

        RedBayesiana red = crearRedABC();

        agregarBinario(red, "D");

        red.crearCPT("D");

        agregarFila(red.getCPT("D"), 0.25);

        MotorInferencia motor = new MotorInferencia(red);

        comprobarResultado(motor.consultar("C", evidencia("D", "No")),0.564);
    }

    // PRUEBAS CON DIFERENTES TAMANOS

    // Prueba 17
    @Test
    public void consultarRedCuatroNodos() {

        RedBayesiana red = crearCadena(4);

        assertEquals(4, red.cantidadNodos());

        MotorInferencia motor = new MotorInferencia(red);

        comprobarResultado(motor.consultar("N4"), 0.6432);
    }

    // Prueba 18
    @Test
    public void consultarRedCincoNodos() {

        RedBayesiana red = crearCadena(5);

        assertEquals(5, red.cantidadNodos());

        MotorInferencia motor = new MotorInferencia(red);

        comprobarResultado(motor.consultar("N5"), 0.65728);
    }

    // Prueba 19
    @Test
    public void consultarRedSeisNodos() {

        RedBayesiana red = crearCadena(6);

        assertEquals(6, red.cantidadNodos());

        MotorInferencia motor = new MotorInferencia(red);

        comprobarResultado(motor.consultar("N6"), 0.662912);
    }

    // Prueba 20
    @Test
    public void consultarRedDiezNodos() {

        RedBayesiana red = crearCadena(10);

        assertEquals(10, red.cantidadNodos());

        MotorInferencia motor = new MotorInferencia(red);

        comprobarResultado(motor.consultar("N10"), 0.6665705472);
    }

    // VARIABLES CON MAS DE DOS ESTADOS

    // Prueba 21
    @Test
    public void consultarVariableTresEstados() {

        RedBayesiana red = new RedBayesiana();

        agregarBinario(red, "A");

        NodoBayesiano nodo = new NodoBayesiano("B");

        nodo.agregarEstado("Bajo");
        nodo.agregarEstado("Medio");
        nodo.agregarEstado("Alto");

        red.agregarNodo(nodo);

        agregarBinario(red, "C");

        red.agregarArco("A", "B");

        red.crearCPT("A");
        red.crearCPT("B");
        red.crearCPT("C");

        agregarFila(red.getCPT("A"), 0.30);
        agregarFila(red.getCPT("C"), 0.50);

        TablaCPT tabla = red.getCPT("B");

        tabla.agregarProbabilidades(Arrays.asList("Si"), new double[]{0.20, 0.30, 0.50});

        tabla.agregarProbabilidades(Arrays.asList("No"), new double[]{0.60, 0.30, 0.10});

        MotorInferencia motor = new MotorInferencia(red);

        Map<String, Double> resultado = motor.consultar("B", evidencia("A", "Si"));

        assertEquals(3, resultado.size());

        assertEquals(0.20, resultado.get("Bajo"), TOLERANCIA);

        assertEquals(0.30, resultado.get("Medio"), TOLERANCIA);

        assertEquals(0.50, resultado.get("Alto"), TOLERANCIA);
    }

    // CONSULTAS CONSECUTIVAS

    // Prueba 22
    @Test
    public void consultarRepetidamente() {

        RedBayesiana red = crearRedABC();

        MotorInferencia motor = new MotorInferencia(red);

        comprobarResultado(motor.consultar("C"), 0.564);

        comprobarResultado(motor.consultar("C", evidencia("A", "Si")), 0.76);

        comprobarResultado(motor.consultar("C", evidencia("A", "No")), 0.48);

        comprobarResultado(motor.consultar("C"), 0.564);

        assertTrue(red.todasCPTCompletas());
    }
}
