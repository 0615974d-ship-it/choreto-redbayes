package com.choredesianas57.redesbayesianas;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;

public class InferenciaConjuntaTest {

    private static final double TOLERANCIA = 1e-9;

    private RedBayesiana crearRed() {

        RedBayesiana red = new RedBayesiana();

        for (String nombre : Arrays.asList("Lluvia", "Mucho", "Mojado")) {

            NodoBayesiano nodo = new NodoBayesiano(nombre);

            nodo.agregarEstado("Si");
            nodo.agregarEstado("No");

            red.agregarNodo(nodo);
        }

        red.agregarArco("Lluvia", "Mojado");
        red.agregarArco("Mucho", "Mojado");

        TablaCPT lluvia = red.crearCPT("Lluvia");

        lluvia.agregarProbabilidades(Collections.emptyList(), new double[]{0.3, 0.7});

        TablaCPT mucho = red.crearCPT("Mucho");

        mucho.agregarProbabilidades(Collections.emptyList(), new double[]{0.4, 0.6});

        TablaCPT mojado = red.crearCPT("Mojado");

        mojado.agregarProbabilidades(Arrays.asList("Si", "Si"), new double[]{0.95, 0.05});

        mojado.agregarProbabilidades(Arrays.asList("Si", "No"), new double[]{0.8, 0.2});

        mojado.agregarProbabilidades(Arrays.asList("No", "Si"), new double[]{0.6, 0.4});

        mojado.agregarProbabilidades(Arrays.asList("No", "No"), new double[]{0.1, 0.9});

        return red;
    }

    private double obtenerValor(Factor factor, String lluvia, String mucho, String mojado) {

        List<String> combinacion = new ArrayList<>();

        for (String variable : factor.getVariables()) {

            switch (variable) {

                case "Lluvia":
                    combinacion.add(lluvia);
                    break;

                case "Mucho":
                    combinacion.add(mucho);
                    break;

                case "Mojado":
                    combinacion.add(mojado);
                    break;

                default:
                    throw new IllegalArgumentException("Variable desconocida");
            }
        }

        return factor.getValor(combinacion);
    }

    @Test
    public void consultaConjuntaSinEvidencia() {

        MotorInferencia motor = new MotorInferencia(crearRed());

        Factor resultado = motor.consultarConjunta(Arrays.asList("Lluvia", "Mucho"), Collections.emptyMap());

        assertEquals(4, resultado.cantidadCombinaciones());

        assertEquals(0.12, obtenerValor(resultado, "Si", "Si", null), TOLERANCIA);

        assertEquals(0.18, obtenerValor(resultado, "Si", "No", null), TOLERANCIA);

        assertEquals(0.28, obtenerValor(resultado, "No", "Si", null), TOLERANCIA);

        assertEquals(0.42, obtenerValor(resultado, "No", "No", null), TOLERANCIA);
    }

    @Test
    public void consultaConjuntaConEvidencia() {

        MotorInferencia motor = new MotorInferencia(crearRed());

        Factor resultado = motor.consultarConjunta(Arrays.asList("Lluvia", "Mucho"), Collections.singletonMap("Mojado", "Si"));

        assertEquals(4, resultado.cantidadCombinaciones());

        assertEquals(0.114 / 0.468, obtenerValor(resultado, "Si", "Si", null), TOLERANCIA);

        assertEquals(0.144 / 0.468, obtenerValor(resultado, "Si", "No", null), TOLERANCIA);

        assertEquals(0.168 / 0.468, obtenerValor(resultado, "No", "Si", null), TOLERANCIA);

        assertEquals(0.042 / 0.468, obtenerValor(resultado, "No", "No", null), TOLERANCIA);
    }

    @Test
    public void distribucionConjuntaCompleta() {

        MotorInferencia motor = new MotorInferencia(crearRed());

        Factor resultado = motor.consultarConjunta(Arrays.asList("Lluvia", "Mucho", "Mojado"), Collections.emptyMap());

        assertEquals(8, resultado.cantidadCombinaciones());

        String[] estados = {"Si", "No"};

        double[] esperados = {0.114, 0.006, 0.144, 0.036, 0.168, 0.112, 0.042, 0.378};

        double suma = 0.0;

        int indice = 0;

        for (String lluvia : estados) {

            for (String mucho : estados) {

                for (String mojado : estados) {

                    double valor = obtenerValor(resultado, lluvia, mucho, mojado);

                    assertEquals(esperados[indice++], valor, TOLERANCIA);

                    suma += valor;
                }
            }
        }

        assertEquals(1.0, suma, TOLERANCIA);
    }
}