package com.choredesianas57.redesbayesianas;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.LinkedHashMap;

import static org.junit.Assert.*;

public class FactorTest {

    private Map<String, List<String>> crearEstadosAB() {

        Map<String, List<String>> estados = new LinkedHashMap<>();

        estados.put("A", Arrays.asList("Si", "No"));

        estados.put("B", Arrays.asList("Si", "No"));

        return estados;
    }

    private Factor crearFactorAB() {

        return new Factor(Arrays.asList("A", "B"), crearEstadosAB());
    }

    @Test
    public void constructorValido() {

        Factor factor = crearFactorAB();

        assertNotNull(factor);

        assertEquals(Arrays.asList("A", "B"), factor.getVariables());

        assertEquals(Arrays.asList("Si", "No"), factor.getEstados("A"));

        assertEquals(4, factor.cantidadCombinaciones());

        assertEquals(0, factor.cantidadValoresRegistrados());

        assertFalse(factor.esCompleto());
    }

    @Test(expected = IllegalArgumentException.class)
    public void constructorVariablesNulas() {

        new Factor(null, crearEstadosAB());
    }

    @Test(expected = IllegalArgumentException.class)
    public void constructorVariablesDuplicadas() {

        new Factor(Arrays.asList("A", "A", "B"), crearEstadosAB());
    }

    @Test(expected = IllegalArgumentException.class)
    public void constructorVariableSinEstados() {

        Map<String, List<String>> estados = crearEstadosAB();

        estados.put("B", new ArrayList<>());

        new Factor(Arrays.asList("A", "B"), estados);
    }

    @Test(expected = IllegalArgumentException.class)
    public void constructorEstadosDuplicados() {

        Map<String, List<String>> estados = crearEstadosAB();

        estados.put("A", Arrays.asList("Si", "Si"));

        new Factor(Arrays.asList("A", "B"), estados);
    }

    @Test
    public void constructorCopiasDefensivas() {

        List<String> variables = new ArrayList<>(Arrays.asList("A", "B"));

        List<String> estadosA = new ArrayList<>(Arrays.asList("Si", "No"));

        Map<String, List<String>> estados = crearEstadosAB();

        estados.put("A", estadosA);

        Factor factor = new Factor(variables, estados);

        variables.clear();

        estadosA.add("Tal vez");

        estados.clear();

        assertEquals(Arrays.asList("A", "B"), factor.getVariables());

        assertEquals(Arrays.asList("Si", "No"), factor.getEstados("A"));

        assertEquals(Arrays.asList("Si", "No"), factor.getEstados("B"));

        assertEquals(4, factor.cantidadCombinaciones());
    }

    private Factor crearFactorABCompleto() {

        Factor factor = crearFactorAB();

        factor.agregarValor(Arrays.asList("Si", "Si"), 0.12);

        factor.agregarValor(Arrays.asList("Si", "No"), 0.18);

        factor.agregarValor(Arrays.asList("No", "Si"), 0.28);

        factor.agregarValor(Arrays.asList("No", "No"), 0.42);

        return factor;
    }

    @Test
    public void agregarYConsultarValor() {

        Factor factor = crearFactorAB();

        factor.agregarValor(Arrays.asList("Si", "Si"), 0.12);

        factor.agregarValor(Arrays.asList("Si", "No"), 1.50);

        factor.agregarValor(Arrays.asList("No", "Si"), 0.0);

        assertEquals(0.12, factor.getValor(Arrays.asList("Si", "Si")),1e-9);

        assertEquals(1.50, factor.getValor(Arrays.asList("Si", "No")),1e-9);

        assertEquals(0.0, factor.getValor(Arrays.asList("No", "Si")),1e-9);

        assertEquals(3, factor.cantidadValoresRegistrados());

        assertFalse(factor.esCompleto());
    }

    @Test
    public void reemplazarValorFactorCompleto() {

        Factor factor = crearFactorABCompleto();

        assertTrue(factor.esCompleto());

        factor.agregarValor(Arrays.asList("Si", "Si"), 1.50);

        assertEquals(1.50, factor.getValor(Arrays.asList("Si", "Si")),1e-9);

        assertEquals(4, factor.cantidadValoresRegistrados());

        assertTrue(factor.esCompleto());
    }

    @Test(expected = IllegalArgumentException.class)
    public void agregarCombinacionTamanoIncorrecto() {

        Factor factor = crearFactorAB();

        factor.agregarValor(Arrays.asList("Si"), 0.50);
    }

    @Test(expected = IllegalArgumentException.class)
    public void agregarCombinacionEstadoInvalido() {

        Factor factor = crearFactorAB();

        factor.agregarValor(Arrays.asList("Si", "Tal vez"), 0.50);
    }

    @Test
    public void agregarValoresInvalidos() {

        Factor factor = crearFactorAB();

        double[] invalidos = {-0.10, Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY};

        for (double valor : invalidos) {

            try {

                factor.agregarValor(Arrays.asList("Si", "Si"), valor);

                fail("Se acepto un valor invalido: " + valor);

            } catch (IllegalArgumentException e) {

                assertEquals(0, factor.cantidadValoresRegistrados());
            }
        }
    }

    @Test(expected = IllegalStateException.class)
    public void consultarValorNoRegistrado() {

        Factor factor = crearFactorAB();

        factor.getValor(Arrays.asList("Si", "Si"));
    }

    @Test
    public void copiasDefensivasClavesYConsultas() {

        Factor factor = crearFactorAB();

        List<String> combinacion = new ArrayList<>(Arrays.asList("Si", "Si"));

        factor.agregarValor(combinacion, 0.12);

        combinacion.set(0, "No");

        List<String> variables = factor.getVariables();

        variables.clear();

        List<String> estados = factor.getEstados("A");

        estados.add("Tal vez");

        assertEquals(0.12, factor.getValor(Arrays.asList("Si", "Si")),1e-9);

        assertEquals(Arrays.asList("A", "B"), factor.getVariables());

        assertEquals(Arrays.asList("Si", "No"), factor.getEstados("A"));

        assertEquals(1, factor.cantidadValoresRegistrados());

        assertEquals(4, factor.cantidadCombinaciones());
    }

    private NodoBayesiano crearNodoBinario(String nombre) {

        NodoBayesiano nodo = new NodoBayesiano(nombre);

        nodo.agregarEstado("Si");

        nodo.agregarEstado("No");

        return nodo;
    }

    @Test
    public void convertirCPTRaiz() {

        RedBayesiana red = new RedBayesiana();

        NodoBayesiano nodo = crearNodoBinario("A");

        red.agregarNodo(nodo);

        TablaCPT tabla = red.crearCPT("A");

        tabla.agregarProbabilidades(new ArrayList<>(), new double[]{0.30, 0.70});

        Factor factor = Factor.desdeCPT(red, "A");

        assertEquals(Arrays.asList("A"), factor.getVariables());

        assertEquals(Arrays.asList("Si", "No"), factor.getEstados("A"));

        assertEquals(2, factor.cantidadCombinaciones());

        assertEquals(2, factor.cantidadValoresRegistrados());

        assertEquals(0.30, factor.getValor(Arrays.asList("Si")),1e-9);

        assertEquals(0.70, factor.getValor(Arrays.asList("No")),1e-9);

        assertTrue(factor.esCompleto());
    }

    @Test
    public void convertirCPTDosPadres() {

        RedBayesiana red = new RedBayesiana();

        red.agregarNodo(crearNodoBinario("A"));

        red.agregarNodo(crearNodoBinario("B"));

        red.agregarNodo(crearNodoBinario("C"));

        red.agregarArco("A", "C");

        red.agregarArco("B", "C");

        TablaCPT tabla = red.crearCPT("C");

        tabla.agregarProbabilidades(Arrays.asList("Si", "Si"), new double[]{0.90, 0.10});

        tabla.agregarProbabilidades(Arrays.asList("Si", "No"), new double[]{0.70, 0.30});

        tabla.agregarProbabilidades(Arrays.asList("No", "Si"), new double[]{0.60, 0.40});

        tabla.agregarProbabilidades(Arrays.asList("No", "No"), new double[]{0.10, 0.90});

        Factor factor = Factor.desdeCPT(red, "C");

        assertEquals(Arrays.asList("A", "B", "C"), factor.getVariables());

        assertEquals(8, factor.cantidadCombinaciones());

        assertEquals(8, factor.cantidadValoresRegistrados());

        assertEquals(0.90, factor.getValor(Arrays.asList("Si", "Si", "Si")),1e-9);

        assertEquals(0.10, factor.getValor(Arrays.asList("Si", "Si", "No")),1e-9);

        assertEquals(0.70, factor.getValor(Arrays.asList("Si", "No", "Si")),1e-9);

        assertEquals(0.30, factor.getValor(Arrays.asList("Si", "No", "No")),1e-9);

        assertEquals(0.60, factor.getValor(Arrays.asList("No", "Si", "Si")),1e-9);

        assertEquals(0.40, factor.getValor(Arrays.asList("No", "Si", "No")),1e-9);

        assertEquals(0.10, factor.getValor(Arrays.asList("No", "No", "Si")),1e-9);

        assertEquals(0.90, factor.getValor(Arrays.asList("No", "No", "No")),1e-9);

        assertTrue(factor.esCompleto());
    }

    @Test
    public void rechazarCPTIncompleta() {

        RedBayesiana red = new RedBayesiana();

        red.agregarNodo(crearNodoBinario("A"));

        red.agregarNodo(crearNodoBinario("B"));

        red.agregarArco("A", "B");

        TablaCPT tabla = red.crearCPT("B");

        tabla.agregarProbabilidades(Arrays.asList("Si"), new double[]{0.80, 0.20});

        assertFalse(tabla.esCompleta());

        try {

            Factor.desdeCPT(red, "B");

            fail("Se acepto una CPT incompleta");

        } catch (IllegalStateException e) {

            assertEquals("La CPT no esta completa", e.getMessage());
        }
    }

    @Test
    public void reducirFactorConEvidencia() {

        Factor factor = crearFactorABCompleto();

        Factor resultado = factor.reducir("A", "Si");

        assertEquals(Arrays.asList("B"), resultado.getVariables());

        assertEquals(Arrays.asList("Si", "No"), resultado.getEstados("B"));

        assertEquals(2, resultado.cantidadCombinaciones());

        assertEquals(2, resultado.cantidadValoresRegistrados());

        assertEquals(0.12, resultado.getValor(Arrays.asList("Si")),1e-9);

        assertEquals(0.18, resultado.getValor(Arrays.asList("No")),1e-9);

        assertTrue(resultado.esCompleto());

        assertNotSame(factor, resultado);

        assertEquals(Arrays.asList("A", "B"), factor.getVariables());

        assertEquals(4, factor.cantidadValoresRegistrados());

        assertEquals(0.42, factor.getValor(Arrays.asList("No", "No")),1e-9);

        assertTrue(factor.esCompleto());
    }

    @Test
    public void reducirFactorEscalar() {

        Map<String, List<String>> estados = new LinkedHashMap<>();

        estados.put("A", Arrays.asList("Si", "No"));

        Factor factor = new Factor(Arrays.asList("A"), estados);

        factor.agregarValor(Arrays.asList("Si"), 0.30);

        factor.agregarValor(Arrays.asList("No"), 0.70);

        Factor resultado = factor.reducir("A", "No");

        assertTrue(resultado.getVariables().isEmpty());

        assertEquals(1, resultado.cantidadCombinaciones());

        assertEquals(1, resultado.cantidadValoresRegistrados());

        assertEquals(0.70, resultado.getValor(new ArrayList<>()),1e-9);

        assertTrue(resultado.esCompleto());

        assertEquals(2, factor.cantidadValoresRegistrados());
    }

    @Test
    public void rechazarEvidenciaInvalida() {

        Factor factor = crearFactorABCompleto();

        try {

            factor.reducir("C", "Si");

            fail("Se acepto una variable inexistente");

        } catch (IllegalArgumentException e) {

            assertEquals("Variable inexistente: C", e.getMessage());
        }

        try {

            factor.reducir("A", "Tal vez");

            fail("Se acepto un estado invalido");

        } catch (IllegalArgumentException e) {

            assertEquals("Estado invalido: Tal vez", e.getMessage());
        }

        assertEquals(4, factor.cantidadValoresRegistrados());

        assertTrue(factor.esCompleto());
    }

    private Factor crearFactorBinario(
            String variable, double valorSi, double valorNo) {

        Map<String, List<String>> estados = new LinkedHashMap<>();

        estados.put(variable, Arrays.asList("Si", "No"));

        Factor factor = new Factor(Arrays.asList(variable), estados);

        factor.agregarValor(Arrays.asList("Si"), valorSi);

        factor.agregarValor(Arrays.asList("No"), valorNo);

        return factor;
    }

    @Test
    public void multiplicarVariablesCompartidas() {

        Factor factor1 = crearFactorABCompleto();

        Map<String, List<String>> estados = new LinkedHashMap<>();

        estados.put("B", Arrays.asList("Si", "No"));

        estados.put("C", Arrays.asList("Si", "No"));

        Factor factor2 = new Factor(Arrays.asList("B", "C"), estados);

        factor2.agregarValor(Arrays.asList("Si", "Si"), 0.80);

        factor2.agregarValor(Arrays.asList("Si", "No"), 0.20);

        factor2.agregarValor(Arrays.asList("No", "Si"), 0.30);

        factor2.agregarValor(Arrays.asList("No", "No"), 0.70);

        Factor resultado = factor1.multiplicar(factor2);

        assertEquals(Arrays.asList("A", "B", "C"), resultado.getVariables());

        assertEquals(8, resultado.cantidadCombinaciones());

        assertEquals(8, resultado.cantidadValoresRegistrados());

        assertEquals(0.096, resultado.getValor(Arrays.asList("Si", "Si", "Si")),1e-9);

        assertEquals(0.024, resultado.getValor(Arrays.asList("Si", "Si", "No")), 1e-9);

        assertEquals(0.054, resultado.getValor(Arrays.asList("Si", "No", "Si")), 1e-9);

        assertEquals(0.126, resultado.getValor(Arrays.asList("Si", "No", "No")), 1e-9);

        assertEquals(0.224, resultado.getValor(Arrays.asList("No", "Si", "Si")), 1e-9);

        assertEquals(0.056, resultado.getValor(Arrays.asList("No", "Si", "No")), 1e-9);

        assertEquals(0.126, resultado.getValor(Arrays.asList("No", "No", "Si")), 1e-9);

        assertEquals(0.294, resultado.getValor(Arrays.asList("No", "No", "No")), 1e-9);

        assertTrue(resultado.esCompleto());

        assertNotSame(factor1, resultado);

        assertNotSame(factor2, resultado);

        assertEquals(4, factor1.cantidadValoresRegistrados());

        assertEquals(4, factor2.cantidadValoresRegistrados());

        assertEquals(0.12, factor1.getValor(Arrays.asList("Si", "Si")), 1e-9);

        assertEquals(0.80, factor2.getValor(Arrays.asList("Si", "Si")), 1e-9);
    }

    @Test
    public void multiplicarSinVariablesCompartidas() {

        Factor factor1 = crearFactorBinario("A", 0.30, 0.70);

        Factor factor2 = crearFactorBinario("B", 0.40, 0.60);

        Factor resultado = factor1.multiplicar(factor2);

        assertEquals(Arrays.asList("A", "B"), resultado.getVariables());

        assertEquals(4, resultado.cantidadCombinaciones());

        assertEquals(4, resultado.cantidadValoresRegistrados());

        assertEquals(0.12, resultado.getValor(Arrays.asList("Si", "Si")), 1e-9);

        assertEquals(0.18, resultado.getValor(Arrays.asList("Si", "No")), 1e-9);

        assertEquals(0.28, resultado.getValor(Arrays.asList("No", "Si")), 1e-9);

        assertEquals(0.42, resultado.getValor(Arrays.asList("No", "No")), 1e-9);

        assertTrue(resultado.esCompleto());
    }

    @Test
    public void multiplicarMismasVariables() {

        Factor factor1 = crearFactorABCompleto();

        Map<String, List<String>> estados = new LinkedHashMap<>();

        estados.put("B", Arrays.asList("No", "Si"));

        estados.put("A", Arrays.asList("No", "Si"));

        Factor factor2 = new Factor(Arrays.asList("B", "A"), estados);

        factor2.agregarValor(Arrays.asList("Si", "Si"), 0.50);

        factor2.agregarValor(Arrays.asList("Si", "No"), 0.20);

        factor2.agregarValor(Arrays.asList("No", "Si"), 0.40);

        factor2.agregarValor(Arrays.asList("No", "No"), 0.80);

        Factor resultado = factor1.multiplicar(factor2);

        assertEquals(Arrays.asList("A", "B"), resultado.getVariables());

        assertEquals(Arrays.asList("Si", "No"), resultado.getEstados("A"));

        assertEquals(4, resultado.cantidadCombinaciones());

        assertEquals(4, resultado.cantidadValoresRegistrados());

        assertEquals(0.060, resultado.getValor(Arrays.asList("Si", "Si")), 1e-9);

        assertEquals(0.072, resultado.getValor(Arrays.asList("Si", "No")), 1e-9);

        assertEquals(0.056, resultado.getValor(Arrays.asList("No", "Si")), 1e-9);

        assertEquals(0.336, resultado.getValor(Arrays.asList("No", "No")), 1e-9);

        assertTrue(resultado.esCompleto());
    }

    @Test
    public void multiplicarFactorEscalar() {

        Factor factor = crearFactorBinario("A", 0.30, 0.70);

        Factor escalar = new Factor(new ArrayList<>(), new LinkedHashMap<>());

        escalar.agregarValor(new ArrayList<>(), 0.50);

        assertTrue(escalar.esCompleto());

        Factor resultado = factor.multiplicar(escalar);

        assertEquals(Arrays.asList("A"), resultado.getVariables());

        assertEquals(2, resultado.cantidadCombinaciones());

        assertEquals(2, resultado.cantidadValoresRegistrados());

        assertEquals(0.15, resultado.getValor(Arrays.asList("Si")), 1e-9);

        assertEquals(0.35, resultado.getValor(Arrays.asList("No")), 1e-9);

        assertTrue(resultado.esCompleto());

        Factor resultadoInverso = escalar.multiplicar(factor);

        assertEquals(Arrays.asList("A"), resultadoInverso.getVariables());

        assertEquals(0.15, resultadoInverso.getValor(Arrays.asList("Si")), 1e-9);

        assertEquals(0.35, resultadoInverso.getValor(Arrays.asList("No")), 1e-9);

        assertTrue(resultadoInverso.esCompleto());
    }

    @Test
    public void rechazarFactoresIncompatibles() {

        Factor factor1 = crearFactorABCompleto();

        Map<String, List<String>> estados = new LinkedHashMap<>();

        estados.put("B", Arrays.asList("Si", "Tal vez"));

        Factor factor2 = new Factor(Arrays.asList("B"), estados);

        factor2.agregarValor(Arrays.asList("Si"), 0.50);

        factor2.agregarValor(Arrays.asList("Tal vez"), 0.50);

        assertTrue(factor2.esCompleto());

        try {

            factor1.multiplicar(factor2);

            fail("Se aceptaron estados incompatibles");

        } catch (IllegalArgumentException e) {

            assertEquals("Estados incompatibles en: B", e.getMessage());
        }

        try {

            factor1.multiplicar(crearFactorAB());

            fail("Se acepto un factor incompleto");

        } catch (IllegalStateException e) {

            assertEquals("Los factores deben estar completos", e.getMessage());
        }

        try {

            factor1.multiplicar(null);

            fail("Se acepto un factor nulo");

        } catch (IllegalArgumentException e) {

            assertEquals("El otro factor no puede ser nulo", e.getMessage());
        }

        assertTrue(factor1.esCompleto());

        assertEquals(4, factor1.cantidadValoresRegistrados());
    }

    @Test
    public void marginalizarFactor() {

        Factor factor = crearFactorABCompleto();

        factor.agregarValor(Arrays.asList("Si", "Si"), 1.12);

        Factor resultado = factor.marginalizar("B");

        assertEquals(Arrays.asList("A"), resultado.getVariables());

        assertEquals(Arrays.asList("Si", "No"), resultado.getEstados("A"));

        assertEquals(2, resultado.cantidadCombinaciones());

        assertEquals(2, resultado.cantidadValoresRegistrados());

        assertEquals(1.30, resultado.getValor(Arrays.asList("Si")), 1e-9);

        assertEquals(0.70, resultado.getValor(Arrays.asList("No")), 1e-9);

        assertTrue(resultado.esCompleto());

        assertNotSame(factor, resultado);

        Factor resultado2 = factor.marginalizar("A");

        assertEquals(Arrays.asList("B"), resultado2.getVariables());

        assertEquals(1.40, resultado2.getValor(Arrays.asList("Si")), 1e-9);

        assertEquals(0.60, resultado2.getValor(Arrays.asList("No")), 1e-9);

        assertTrue(resultado2.esCompleto());

        assertEquals(Arrays.asList("A", "B"), factor.getVariables());

        assertEquals(4, factor.cantidadValoresRegistrados());

        assertEquals(1.12, factor.getValor(Arrays.asList("Si", "Si")), 1e-9);

        assertTrue(factor.esCompleto());
    }

    @Test
    public void marginalizarFactorEscalar() {

        Factor factor = crearFactorBinario("A", 0.30, 0.90);

        Factor resultado = factor.marginalizar("A");

        assertTrue(resultado.getVariables().isEmpty());

        assertEquals(1, resultado.cantidadCombinaciones());

        assertEquals(1, resultado.cantidadValoresRegistrados());

        assertEquals(1.20, resultado.getValor(new ArrayList<>()), 1e-9);

        assertTrue(resultado.esCompleto());

        assertNotSame(factor, resultado);

        assertEquals(2, factor.cantidadValoresRegistrados());

        assertTrue(factor.esCompleto());
    }

    @Test
    public void rechazarMarginalizacionInvalida() {

        Factor factor = crearFactorABCompleto();

        try {

            factor.marginalizar("C");

            fail("Se acepto una variable inexistente");

        } catch (IllegalArgumentException e) {

            assertEquals("Variable inexistente: C", e.getMessage());
        }

        Factor incompleto = crearFactorAB();

        incompleto.agregarValor(Arrays.asList("Si", "Si"), 0.12);

        assertFalse(incompleto.esCompleto());

        try {

            incompleto.marginalizar("A");

            fail("Se acepto un factor incompleto");

        } catch (IllegalStateException e) {

            assertEquals("El factor no esta completo", e.getMessage());
        }

        assertEquals(4, factor.cantidadValoresRegistrados());

        assertTrue(factor.esCompleto());

        assertEquals(1, incompleto.cantidadValoresRegistrados());

        assertFalse(incompleto.esCompleto());
    }

    @Test
    public void normalizarFactor() {

        Factor factor = crearFactorABCompleto();

        factor.agregarValor(Arrays.asList("Si", "Si"), 1.12);

        Factor resultado = factor.normalizar();

        assertEquals(Arrays.asList("A", "B"), resultado.getVariables());

        assertEquals(Arrays.asList("Si", "No"), resultado.getEstados("A"));

        assertEquals(Arrays.asList("Si", "No"), resultado.getEstados("B"));

        assertEquals(4, resultado.cantidadCombinaciones());

        assertEquals(4, resultado.cantidadValoresRegistrados());

        assertEquals(0.56, resultado.getValor(Arrays.asList("Si", "Si")), 1e-9);

        assertEquals(0.09, resultado.getValor(Arrays.asList("Si", "No")), 1e-9);

        assertEquals(0.14, resultado.getValor(Arrays.asList("No", "Si")), 1e-9);

        assertEquals(0.21, resultado.getValor(Arrays.asList("No", "No")), 1e-9);

        double suma = resultado.getValor(Arrays.asList("Si", "Si")) + resultado.getValor(Arrays.asList("Si", "No")) + resultado.getValor(Arrays.asList("No", "Si"))
                + resultado.getValor(Arrays.asList("No", "No"));

        assertEquals(1.0, suma, 1e-9);

        assertTrue(resultado.esCompleto());

        assertNotSame(factor, resultado);

        assertEquals(1.12, factor.getValor(Arrays.asList("Si", "Si")), 1e-9);

        assertEquals(4, factor.cantidadValoresRegistrados());

        assertTrue(factor.esCompleto());
    }

    @Test
    public void normalizarFactorEscalar() {

        Factor escalar = new Factor(new ArrayList<>(), new LinkedHashMap<>());

        escalar.agregarValor(new ArrayList<>(), 0.35);

        assertTrue(escalar.esCompleto());

        Factor resultado = escalar.normalizar();

        assertTrue(resultado.getVariables().isEmpty());

        assertEquals(1, resultado.cantidadCombinaciones());

        assertEquals(1, resultado.cantidadValoresRegistrados());

        assertEquals(1.0, resultado.getValor(new ArrayList<>()), 1e-9);

        assertTrue(resultado.esCompleto());

        assertNotSame(escalar, resultado);

        assertEquals(0.35, escalar.getValor(new ArrayList<>()), 1e-9);
    }

    @Test
    public void rechazarNormalizacionInvalida() {

        Factor factorCero = crearFactorBinario("A", 0.0, 0.0);

        assertTrue(factorCero.esCompleto());

        try {

            factorCero.normalizar();

            fail("Se normalizo un factor con suma cero");

        } catch (IllegalStateException e) {

            assertEquals("No se puede normalizar el factor", e.getMessage());
        }

        Factor incompleto = crearFactorAB();

        try {

            incompleto.normalizar();

            fail("Se normalizo un factor incompleto");

        } catch (IllegalStateException e) {

            assertEquals("El factor no esta completo", e.getMessage());
        }

        Factor factorGrande = crearFactorBinario("A", Double.MAX_VALUE, Double.MAX_VALUE);

        assertTrue(factorGrande.esCompleto());

        try {

            factorGrande.normalizar();

            fail("Se normalizo un factor con suma infinita");

        } catch (IllegalStateException e) {

            assertEquals("No se puede normalizar el factor", e.getMessage());
        }

        assertEquals(2, factorCero.cantidadValoresRegistrados());

        assertEquals(0, incompleto.cantidadValoresRegistrados());

        assertEquals(2, factorGrande.cantidadValoresRegistrados());
    }

}