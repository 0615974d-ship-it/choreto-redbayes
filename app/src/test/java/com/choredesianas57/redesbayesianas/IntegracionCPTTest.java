package com.choredesianas57.redesbayesianas;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.Collections;

public class IntegracionCPTTest {

    private NodoBayesiano crearNodoBinario(String nombre) {

        NodoBayesiano nodo = new NodoBayesiano(nombre);

        nodo.agregarEstado("Si");
        nodo.agregarEstado("No");

        return nodo;
    }

    private RedBayesiana crearRedPrueba() {

        RedBayesiana red = new RedBayesiana();

        red.agregarNodo(crearNodoBinario("A"));
        red.agregarNodo(crearNodoBinario("B"));
        red.agregarNodo(crearNodoBinario("C"));

        red.agregarArco("A", "C");
        red.agregarArco("B", "C");

        return red;
    }

    @Test
    public void comprobarCrearCPT() {

        RedBayesiana red = crearRedPrueba();

        TablaCPT cpt = red.crearCPT("C");

        assertSame(cpt, red.getCPT("C"));

        assertEquals(4, cpt.cantidadFilas());
        assertEquals(2, cpt.cantidadColumnas());

        assertFalse(red.todasCPTCompletas());
    }

    @Test
    public void comprobarRedCompleta() {

        RedBayesiana red = crearRedPrueba();

        TablaCPT a = red.crearCPT("A");
        TablaCPT b = red.crearCPT("B");
        TablaCPT c = red.crearCPT("C");

        a.agregarProbabilidades(Collections.emptyList(), new double[]{0.30, 0.70});

        b.agregarProbabilidades(Collections.emptyList(), new double[]{0.40, 0.60});

        c.agregarProbabilidades(Arrays.asList("Si", "Si"), new double[]{0.99, 0.01});

        c.agregarProbabilidades(Arrays.asList("Si", "No"), new double[]{0.90, 0.10});

        c.agregarProbabilidades(Arrays.asList("No", "Si"), new double[]{0.80, 0.20});

        assertFalse(red.todasCPTCompletas());

        c.agregarProbabilidades(Arrays.asList("No", "No"), new double[]{0.05, 0.95});

        assertTrue(red.todasCPTCompletas());
    }


    @Test(expected = IllegalStateException.class)
    public void comprobarCPTInexistente() {

        RedBayesiana red = crearRedPrueba();

        red.getCPT("A");
    }

    @Test(expected = IllegalStateException.class)
    public void comprobarCambioDePadres() {

        RedBayesiana red = crearRedPrueba();

        red.crearCPT("B");

        red.agregarArco("A", "B");

        red.getCPT("B");
    }

    @Test
    public void comprobarCambioDeEstados() {

        RedBayesiana red = crearRedPrueba();

        TablaCPT cpt = red.crearCPT("A");

        cpt.agregarProbabilidades(Collections.emptyList(), new double[]{0.30, 0.70});

        assertTrue(cpt.esCompleta());

        red.getNodo("A").agregarEstado("Tal vez");

        assertFalse(cpt.esCompleta());
        assertFalse(cpt.coincideEstructura(red.getNodo("A"), Collections.emptyList()));
    }

}