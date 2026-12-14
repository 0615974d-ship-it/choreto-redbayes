package com.choredesianas57.redesbayesianas;

import org.junit.Test;
import static org.junit.Assert.*;

public class MotorHMMTest {

    private static final double TOLERANCIA = 1e-9;

    private ModeloHMM crearModelo() {
        return new ModeloHMM(new String[]{"E1", "E2"}, new String[]{"O1", "O2", "O3"}, new double[][]{{0.7, 0.3}, {0.4, 0.6}},
                new double[][]{{0.1, 0.4, 0.5}, {0.6, 0.3, 0.1}}, new double[]{0.6, 0.4});
    }

    @Test
    public void calcularForward() {
        MotorHMM motor = new MotorHMM(crearModelo());
        String[] secuencia = {"O1", "O2", "O3"};
        assertEquals(0.033612, motor.probabilidadForward(secuencia), TOLERANCIA);
    }

    @Test
    public void calcularBackward() {
        MotorHMM motor = new MotorHMM(crearModelo());
        String[] secuencia = {"O1", "O2", "O3"};
        assertEquals(0.033612, motor.probabilidadBackward(secuencia), TOLERANCIA);
    }

    @Test
    public void comprobarMatrizAlfa() {
        MotorHMM motor = new MotorHMM(crearModelo());
        double[][] alfa = motor.calcularForward(new String[]{"O1", "O2", "O3"});
        assertArrayEquals(new double[]{0.06, 0.24}, alfa[0], TOLERANCIA);
        assertArrayEquals(new double[]{0.0552, 0.0486}, alfa[1], TOLERANCIA);
        assertArrayEquals(new double[]{0.02904, 0.004572}, alfa[2], TOLERANCIA);
    }

    @Test
    public void comprobarMatrizBeta() {
        MotorHMM motor = new MotorHMM(crearModelo());
        double[][] beta = motor.calcularBackward(new String[]{"O1", "O2", "O3"});
        assertArrayEquals(new double[]{0.1298, 0.1076}, beta[0], TOLERANCIA);
        assertArrayEquals(new double[]{0.38, 0.26}, beta[1], TOLERANCIA);
        assertArrayEquals(new double[]{1.0, 1.0}, beta[2], TOLERANCIA);
    }

    @Test
    public void comprobarCoincidencia() {
        MotorHMM motor = new MotorHMM(crearModelo());
        String[] secuencia = {"O3", "O1", "O2", "O2"};
        assertEquals(motor.probabilidadForward(secuencia), motor.probabilidadBackward(secuencia), TOLERANCIA);
    }

    @Test
    public void secuenciaDeUnaObservacion() {
        MotorHMM motor = new MotorHMM(crearModelo());
        String[] secuencia = {"O1"};
        assertEquals(0.3, motor.probabilidadForward(secuencia), TOLERANCIA);
        assertEquals(0.3, motor.probabilidadBackward(secuencia), TOLERANCIA);
    }

    @Test(expected = IllegalArgumentException.class)
    public void rechazarObservacionDesconocida() {
        MotorHMM motor = new MotorHMM(crearModelo());
        motor.calcularForward(new String[]{"O4"});
    }

    @Test(expected = IllegalArgumentException.class)
    public void rechazarSecuenciaVacia() {
        MotorHMM motor = new MotorHMM(crearModelo());
        motor.calcularBackward(new String[]{});
    }

    @Test(expected = IllegalArgumentException.class)
    public void rechazarDistribucionInicialInvalida() {
        new ModeloHMM(new String[]{"E1", "E2"}, new String[]{"O1"}, new double[][]{{0.7, 0.3}, {0.4, 0.6}},
                new double[][]{{1.0}, {1.0}}, new double[]{0.5, 0.8});
    }

    @Test(expected = IllegalArgumentException.class)
    public void rechazarMatrizTransicionInvalida() {
        new ModeloHMM(new String[]{"E1", "E2"}, new String[]{"O1"}, new double[][]{{0.7, 0.5}, {0.4, 0.6}},
                new double[][]{{1.0}, {1.0}}, new double[]{0.6, 0.4});
    }
}