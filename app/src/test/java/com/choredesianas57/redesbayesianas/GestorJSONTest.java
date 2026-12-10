package com.choredesianas57.redesbayesianas;

import org.junit.Test;
import org.json.JSONArray;
import org.json.JSONObject;
import org.json.JSONException;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.Assert.*;

public class GestorJSONTest {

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

    private JSONObject crearDocumento() throws JSONException {

        return new JSONObject(GestorJSON.exportar(crearRed()));
    }

    @Test
    public void exportarEImportarRed() throws JSONException {

        RedBayesiana original = crearRed();

        String json = GestorJSON.exportar(original);

        RedBayesiana recuperada = GestorJSON.importar(json);

        assertNotSame(original, recuperada);

        assertEquals(3, recuperada.cantidadNodos());

        assertTrue(recuperada.todasCPTCompletas());

        for (NodoBayesiano nodo : original.getNodos()) {

            String nombre = nodo.getNombre();

            assertEquals(nodo.getEstados(), recuperada.getNodo(nombre).getEstados());

            assertEquals(original.getPadres(nombre), recuperada.getPadres(nombre));
        }

        assertEquals(json, GestorJSON.exportar(recuperada));
    }

    @Test
    public void conservarResultadosInferencia() throws JSONException {

        String json = GestorJSON.exportar(crearRed());

        RedBayesiana recuperada = GestorJSON.importar(json);

        MotorInferencia motor = new MotorInferencia(recuperada);

        Factor resultado = motor.consultarConjunta(Collections.singletonList("Mojado"), Collections.emptyMap());

        assertEquals(0.468, resultado.getValor(Collections.singletonList("Si")), TOLERANCIA);

        assertEquals(0.532, resultado.getValor(Collections.singletonList("No")), TOLERANCIA);
    }

    @Test(expected = IllegalArgumentException.class)
    public void rechazarFormatoIncorrecto() throws JSONException {

        JSONObject documento = crearDocumento();

        documento.put("formato", "formato-invalido");

        GestorJSON.importar(documento.toString());
    }

    @Test(expected = JSONException.class)
    public void rechazarJSONMalFormado() throws JSONException {

        GestorJSON.importar("{");
    }

    @Test(expected = IllegalArgumentException.class)
    public void rechazarCantidadIncorrectaDeNodos() throws JSONException {

        JSONObject documento = crearDocumento();

        documento.put("nodos", new JSONArray());

        GestorJSON.importar(documento.toString());
    }

    @Test(expected = IllegalArgumentException.class)
    public void rechazarFilasDuplicadas() throws JSONException {

        JSONObject documento = crearDocumento();

        JSONArray filas = documento.getJSONArray("nodos").getJSONObject(2).getJSONArray("cpt");

        filas.put(1, filas.getJSONObject(0));

        GestorJSON.importar(documento.toString());
    }

    @Test(expected = IllegalArgumentException.class)
    public void rechazarCPTIncompleta() throws JSONException {

        JSONObject documento = crearDocumento();

        JSONArray filas = documento.getJSONArray("nodos").getJSONObject(2).getJSONArray("cpt");

        filas.remove(0);

        GestorJSON.importar(documento.toString());
    }

    @Test(expected = IllegalArgumentException.class)
    public void rechazarProbabilidadNoNumerica() throws JSONException {

        JSONObject documento = crearDocumento();

        documento.getJSONArray("nodos").getJSONObject(0).getJSONArray("cpt").getJSONObject(0).getJSONArray("probabilidades").put(0, "invalido");

        GestorJSON.importar(documento.toString());
    }

    @Test(expected = IllegalArgumentException.class)
    public void rechazarSumaIncorrecta() throws JSONException {

        JSONObject documento = crearDocumento();

        documento.getJSONArray("nodos").getJSONObject(0).getJSONArray("cpt").getJSONObject(0).getJSONArray("probabilidades").put(0, 0.9);

        GestorJSON.importar(documento.toString());
    }

    @Test(expected = IllegalArgumentException.class)
    public void rechazarRedConCiclo() throws JSONException {

        JSONObject documento = crearDocumento();

        documento.getJSONArray("nodos").getJSONObject(0).getJSONArray("padres").put("Mojado");

        GestorJSON.importar(documento.toString());
    }

    @Test(expected = IllegalStateException.class)
    public void rechazarExportacionIncompleta() throws JSONException {

        RedBayesiana red = crearRed();

        red.crearCPT("Mojado");

        GestorJSON.exportar(red);
    }
}