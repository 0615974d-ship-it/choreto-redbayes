package com.choredesianas57.redesbayesianas;

import org.junit.Test;
import static org.junit.Assert.*;

public class RedBayesianaTest {

    @Test
    public void comprobarAgregarNodo(){
        RedBayesiana red = new RedBayesiana();
        NodoBayesiano nodo = new NodoBayesiano("Lluvia");

        red.agregarNodo(nodo);

        assertEquals(1, red.cantidadNodos());
        assertEquals(nodo, red.getNodo("Lluvia"));
        assertEquals(1, red.getNodos().size());
    }

    @Test
    public void comprobarNodoInexistente() {
        RedBayesiana red = new RedBayesiana();

        assertNull(red.getNodo("Viento"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void comprobarNodoDuplicado(){
        RedBayesiana red = new RedBayesiana();

        red.agregarNodo(new NodoBayesiano("Lluvia"));
        red.agregarNodo(new NodoBayesiano("Lluvia"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void comprobarNodoNulo(){
        RedBayesiana red = new RedBayesiana();

        red.agregarNodo(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void comprobarLimiteNodos(){
        RedBayesiana red = new RedBayesiana();

        for (int i = 1; i <= 10; i++) {
            red.agregarNodo(new NodoBayesiano("Nodo" + i));
        }

        assertEquals(10, red.cantidadNodos());
        red.agregarNodo(new NodoBayesiano("Nodo11"));
    }
    private RedBayesiana crearRedPrueba() {

        RedBayesiana red = new RedBayesiana();

        red.agregarNodo(new NodoBayesiano("A"));
        red.agregarNodo(new NodoBayesiano("B"));
        red.agregarNodo(new NodoBayesiano("C"));
        red.agregarNodo(new NodoBayesiano("D"));

        return red;
    }

    @Test
    public void comprobarArcoValido() {

        RedBayesiana red = crearRedPrueba();

        red.agregarArco("A", "B");

        assertEquals(1, red.getPadres("B").size());
        assertEquals("A", red.getPadres("B").get(0));
    }

    @Test
    public void comprobarMultiplesPadres() {

        RedBayesiana red = crearRedPrueba();

        red.agregarArco("A", "C");
        red.agregarArco("B", "C");

        assertEquals(2, red.getPadres("C").size());
        assertTrue(red.getPadres("C").contains("A"));
        assertTrue(red.getPadres("C").contains("B"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void comprobarArcoDuplicado() {

        RedBayesiana red = crearRedPrueba();

        red.agregarArco("A", "B");
        red.agregarArco("A", "B");
    }

    @Test(expected = IllegalArgumentException.class)
    public void comprobarAutoarco() {

        RedBayesiana red = crearRedPrueba();

        red.agregarArco("A", "A");
    }

    @Test(expected = IllegalArgumentException.class)
    public void comprobarNodoInexistenteEnArco() {

        RedBayesiana red = crearRedPrueba();

        red.agregarArco("A", "Z");
    }

    @Test(expected = IllegalArgumentException.class)
    public void comprobarCicloDirecto() {

        RedBayesiana red = crearRedPrueba();

        red.agregarArco("A", "B");
        red.agregarArco("B", "A");
    }

    @Test(expected = IllegalArgumentException.class)
    public void comprobarCicloIndirecto() {

        RedBayesiana red = crearRedPrueba();

        red.agregarArco("A", "B");
        red.agregarArco("B", "C");
        red.agregarArco("C", "D");
        red.agregarArco("D", "A");
    }

    @Test
    public void comprobarIntegridadDeRed() {

        RedBayesiana red = crearRedPrueba();

        red.agregarArco("A", "B");
        red.agregarArco("B", "C");

        try {
            red.agregarArco("C", "A");
            fail("Debió rechazar el ciclo");
        } catch (IllegalArgumentException e) {
            assertTrue(red.getPadres("A").isEmpty());
            assertEquals("A", red.getPadres("B").get(0));
            assertEquals("B", red.getPadres("C").get(0));
            assertEquals(4, red.cantidadNodos());
        }
    }
}
