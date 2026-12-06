
package com.choredesianas57.redesbayesianas;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class TablaCPTTest {

    private NodoBayesiano crearNodoBinario(String nombre) {

        NodoBayesiano nodo = new NodoBayesiano(nombre);

        nodo.agregarEstado("Si");
        nodo.agregarEstado("No");

        return nodo;
    }

    @Test
    public void comprobarDimensionesNodoRaiz() {

        NodoBayesiano lluvia = crearNodoBinario("Lluvia");

        TablaCPT cpt = new TablaCPT(lluvia, Collections.emptyList());

        assertEquals(1, cpt.cantidadFilas());
        assertEquals(2, cpt.cantidadColumnas());
        assertEquals(2, cpt.cantidadProbabilidades());
        assertEquals(0, cpt.cantidadFilasRegistradas());
        assertFalse(cpt.esCompleta());
    }

    @Test
    public void comprobarDimensionesDosPadres() {

        NodoBayesiano a = crearNodoBinario("A");
        NodoBayesiano b = crearNodoBinario("B");
        NodoBayesiano c = crearNodoBinario("C");

        c.agregarEstado("Tal vez");

        TablaCPT cpt = new TablaCPT(c, Arrays.asList(a, b));

        assertEquals(4, cpt.cantidadFilas());
        assertEquals(3, cpt.cantidadColumnas());
        assertEquals(12, cpt.cantidadProbabilidades());
    }

    @Test
    public void comprobarProbabilidadesNodoRaiz() {

        NodoBayesiano lluvia = crearNodoBinario("Lluvia");

        TablaCPT cpt = new TablaCPT(lluvia, Collections.emptyList());

        cpt.agregarProbabilidades(Collections.emptyList(), new double[]{0.30, 0.70});

        assertArrayEquals(new double[]{0.30, 0.70}, cpt.getProbabilidades(Collections.emptyList()),1e-9);

        assertEquals(0.30, cpt.getProbabilidad(Collections.emptyList(), "Si"),1e-9);

        assertTrue(cpt.esCompleta());
    }

    @Test
    public void comprobarProbabilidadCondicional() {

        NodoBayesiano lluvia = crearNodoBinario("Lluvia");
        NodoBayesiano cesped = crearNodoBinario("Cesped");

        TablaCPT cpt = new TablaCPT(cesped, Arrays.asList(lluvia));

        cpt.agregarProbabilidades(Arrays.asList("Si"), new double[]{0.90, 0.10});

        cpt.agregarProbabilidades(Arrays.asList("No"), new double[]{0.20, 0.80});

        assertEquals(0.90, cpt.getProbabilidad(Arrays.asList("Si"), "Si"),1e-9);

        assertEquals(0.80, cpt.getProbabilidad(Arrays.asList("No"), "No"),1e-9);

        assertTrue(cpt.esCompleta());
    }

    @Test(expected = IllegalArgumentException.class)
    public void comprobarProbabilidadNegativa() {

        NodoBayesiano nodo = crearNodoBinario("A");

        TablaCPT cpt = new TablaCPT(nodo, Collections.emptyList());

        cpt.agregarProbabilidades(Collections.emptyList(), new double[]{-0.20, 1.20});
    }

    @Test(expected = IllegalArgumentException.class)
    public void comprobarSumaIncorrecta() {

        NodoBayesiano nodo = crearNodoBinario("A");

        TablaCPT cpt = new TablaCPT(nodo, Collections.emptyList());

        cpt.agregarProbabilidades(Collections.emptyList(), new double[]{0.50, 0.30});
    }

    @Test(expected = IllegalArgumentException.class)
    public void comprobarProbabilidadNaN() {

        NodoBayesiano nodo = crearNodoBinario("A");

        TablaCPT cpt = new TablaCPT(nodo, Collections.emptyList());

        cpt.agregarProbabilidades(Collections.emptyList(), new double[]{Double.NaN, 0.50});
    }

    @Test(expected = IllegalStateException.class)
    public void comprobarFilaInexistente() {

        NodoBayesiano nodo = crearNodoBinario("A");

        TablaCPT cpt = new TablaCPT(nodo, Collections.emptyList());

        cpt.getProbabilidades(Collections.emptyList());
    }

    @Test
    public void comprobarCopiasDefensivas() {

        NodoBayesiano a = crearNodoBinario("A");
        NodoBayesiano b = crearNodoBinario("B");

        TablaCPT cpt = new TablaCPT(b, Arrays.asList(a));

        List<String> clave = new ArrayList<>();
        clave.add("Si");

        double[] valores = {0.90, 0.10};

        cpt.agregarProbabilidades(clave, valores);

        clave.set(0, "No");
        valores[0] = 0.50;

        double[] consulta = cpt.getProbabilidades(Arrays.asList("Si"));

        consulta[0] = 0.20;

        assertArrayEquals(new double[]{0.90, 0.10}, cpt.getProbabilidades(Arrays.asList("Si")),1e-9);
    }

    @Test
    public void comprobarTablaCompleta() {

        NodoBayesiano a = crearNodoBinario("A");
        NodoBayesiano b = crearNodoBinario("B");

        TablaCPT cpt = new TablaCPT(b, Arrays.asList(a));

        assertFalse(cpt.esCompleta());

        cpt.agregarProbabilidades(Arrays.asList("Si"), new double[]{0.70, 0.30});

        assertFalse(cpt.esCompleta());

        cpt.agregarProbabilidades(Arrays.asList("No"), new double[]{0.20, 0.80});

        assertTrue(cpt.esCompleta());

        cpt.agregarProbabilidades(Arrays.asList("Si"), new double[]{0.60, 0.40});

        assertEquals(2, cpt.cantidadFilasRegistradas());
        assertTrue(cpt.esCompleta());
    }

}
