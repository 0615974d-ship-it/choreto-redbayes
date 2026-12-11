package com.choredesianas57.redesbayesianas;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.Assert.*;

public class EdicionRedTest {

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

        red.crearCPT("Lluvia").agregarProbabilidades(Collections.emptyList(), new double[]{0.3, 0.7});

        red.crearCPT("Mucho").agregarProbabilidades(Collections.emptyList(), new double[]{0.4, 0.6});

        TablaCPT tabla = red.crearCPT("Mojado");

        tabla.agregarProbabilidades(Arrays.asList("Si", "Si"), new double[]{0.95, 0.05});

        tabla.agregarProbabilidades(Arrays.asList("Si", "No"), new double[]{0.8, 0.2});

        tabla.agregarProbabilidades(Arrays.asList("No", "Si"), new double[]{0.6, 0.4});

        tabla.agregarProbabilidades(Arrays.asList("No", "No"), new double[]{0.1, 0.9});

        return red;
    }

    @Test
    public void renombrarNodoConservaProbabilidades() {

        RedBayesiana original = crearRed();

        RedBayesiana nueva = original.editarNodo("Lluvia", "Clima", Arrays.asList("Si", "No"));

        assertNull(nueva.getNodo("Lluvia"));

        assertNotNull(nueva.getNodo("Clima"));

        assertNotNull(original.getNodo("Lluvia"));

        assertEquals(Arrays.asList("Clima", "Mucho"), nueva.getPadres("Mojado"));

        assertTrue(nueva.todasCPTCompletas());

        MotorInferencia motor = new MotorInferencia(nueva);

        Factor resultado = motor.consultarConjunta(Collections.singletonList("Mojado"), Collections.emptyMap());

        assertEquals(0.468, resultado.getValor(Collections.singletonList("Si")), TOLERANCIA);
    }

    @Test
    public void cambiarEstadosInvalidaCPTAfectadas() {

        RedBayesiana red = crearRed().editarNodo("Lluvia", "Lluvia", Arrays.asList("Si", "No", "Leve"));

        assertEquals(3, red.getNodo("Lluvia").getEstados().size());

        assertTrue(red.getCPT("Mucho").esCompleta());

        assertFalse(red.todasCPTCompletas());

        try {

            red.getCPT("Lluvia");

            fail("La CPT debio invalidarse");

        } catch (IllegalStateException esperado) {
        }

        try {

            red.getCPT("Mojado");

            fail("La CPT del hijo debio invalidarse");

        } catch (IllegalStateException esperado) {
        }
    }

    @Test
    public void rechazarNombreDuplicado() {

        RedBayesiana red = crearRed();

        try {

            red.editarNodo("Lluvia", "Mucho", Arrays.asList("Si", "No"));

            fail("Debio rechazar el nombre duplicado");

        } catch (IllegalArgumentException esperado) {

            assertTrue(red.todasCPTCompletas());

            assertNotNull(red.getNodo("Lluvia"));
        }
    }

    @Test
    public void eliminarArco() {

        RedBayesiana red = crearRed();

        red.eliminarArco("Lluvia", "Mojado");

        assertEquals(Collections.singletonList("Mucho"), red.getPadres("Mojado"));

        assertTrue(red.getCPT("Lluvia").esCompleta());

        assertTrue(red.getCPT("Mucho").esCompleta());

        assertFalse(red.todasCPTCompletas());
    }

    @Test
    public void modificarArco() {

        RedBayesiana red = crearRed();

        red.reemplazarArco("Lluvia", "Mojado", "Lluvia", "Mucho");

        assertEquals(Collections.singletonList("Lluvia"), red.getPadres("Mucho"));

        assertEquals(Collections.singletonList("Mucho"), red.getPadres("Mojado"));

        assertTrue(red.getCPT("Lluvia").esCompleta());

        assertFalse(red.todasCPTCompletas());
    }

    @Test
    public void rechazarModificacionQueGeneraCiclo() {

        RedBayesiana red = crearRed();

        try {
            red.reemplazarArco("Lluvia", "Mojado", "Mojado", "Mucho");

            fail("Debio rechazar el ciclo");

        } catch (IllegalArgumentException esperado) {

            assertEquals(Arrays.asList("Lluvia", "Mucho"), red.getPadres("Mojado"));

            assertTrue(red.todasCPTCompletas());
        }
    }

    @Test
    public void guardarYRecuperarRedModificada() throws Exception {

        RedBayesiana red = crearRed().editarNodo("Lluvia", "Clima", Arrays.asList("Si", "No"));

        red.getCPT("Clima").agregarProbabilidades(Collections.emptyList(), new double[]{0.5, 0.5});

        String json = GestorJSON.exportar(red);

        RedBayesiana recuperada = GestorJSON.importar(json);

        assertNotNull(recuperada.getNodo("Clima"));

        assertNull(recuperada.getNodo("Lluvia"));

        assertTrue(recuperada.todasCPTCompletas());

        MotorInferencia motor = new MotorInferencia(recuperada);

        Factor resultado = motor.consultarConjunta(Collections.singletonList("Mojado"), Collections.emptyMap());

        assertEquals(0.58, resultado.getValor(Collections.singletonList("Si")), TOLERANCIA);
    }

    @Test(expected = IllegalStateException.class)
    public void rechazarRedConMenosDeTresNodos() {

        RedBayesiana red = new RedBayesiana();

        NodoBayesiano nodo = new NodoBayesiano("A");

        nodo.agregarEstado("Si");
        nodo.agregarEstado("No");

        red.agregarNodo(nodo);

        MotorInferencia motor = new MotorInferencia(red);

        motor.consultarConjunta(Collections.singletonList("A"), Collections.emptyMap());
    }

    @Test(expected = IllegalStateException.class)
    public void rechazarConsultaConCPTIncompletas() {

        RedBayesiana red = crearRed();

        red.crearCPT("Mojado");

        MotorInferencia motor = new MotorInferencia(red);

        motor.consultarConjunta(Collections.singletonList("Mojado"), Collections.emptyMap());
    }

    @Test
    public void rechazarEvidenciaImposible() {

        RedBayesiana red = crearRed();

        red.getCPT("Lluvia").agregarProbabilidades(Collections.emptyList(), new double[]{0.0, 1.0});

        MotorInferencia motor = new MotorInferencia(red);

        try {

            motor.consultarConjunta(Collections.singletonList("Mojado"), Collections.singletonMap("Lluvia", "Si"));

            fail("Debio rechazar la evidencia imposible");

        } catch (IllegalArgumentException | IllegalStateException esperado) {
        }
    }
}