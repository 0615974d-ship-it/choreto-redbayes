package com.choredesianas57.redesbayesianas;

import org.junit.Test;
import static org.junit.Assert.*;

public class NodoBayesianoTest {

    @Test
    public void comprobarNombre() {
        NodoBayesiano nodo = new NodoBayesiano("Lluvia");

        assertEquals("Lluvia", nodo.getNombre());
    }

    @Test
    public void comprobarEstados() {
        NodoBayesiano nodo = new NodoBayesiano("Lluvia");

        nodo.agregarEstado("Si");
        nodo.agregarEstado("No");

        assertEquals(2, nodo.getEstados().size());
        assertEquals("Si", nodo.getEstados().get(0));
        assertEquals("No", nodo.getEstados().get(1));
    }

    @Test(expected = IllegalArgumentException.class)
    public void comprobarEstadoDuplicado() {
        NodoBayesiano nodo = new NodoBayesiano("Lluvia");

        nodo.agregarEstado("Si");
        nodo.agregarEstado("Si");
    }
}
