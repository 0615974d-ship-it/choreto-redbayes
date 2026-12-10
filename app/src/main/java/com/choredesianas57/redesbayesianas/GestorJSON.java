package com.choredesianas57.redesbayesianas;

import org.json.JSONArray;
import org.json.JSONObject;
import org.json.JSONException;

import java.util.ArrayList;
import java.util.List;
import java.util.HashSet;
import java.util.Set;
public class GestorJSON {

    private static final String FORMATO = "choredesianas57-1";

    public static String exportar(RedBayesiana red) throws JSONException {

        if (red == null) {

            throw new IllegalArgumentException("Red invalida");
        }

        if (red.cantidadNodos() < 3 || red.cantidadNodos() > 10) {

            throw new IllegalStateException("La red debe contener entre 3 y 10 nodos");
        }

        if (!red.todasCPTCompletas()) {

            throw new IllegalStateException("Completa todas las tablas CPT");
        }

        JSONObject documento = new JSONObject();

        documento.put("formato", FORMATO);

        JSONArray nodos = new JSONArray();

        for (NodoBayesiano nodo : red.getNodos()) {

            JSONObject objetoNodo = new JSONObject();

            String nombre = nodo.getNombre();

            objetoNodo.put("nombre", nombre);

            objetoNodo.put("estados", new JSONArray(nodo.getEstados()));

            List<String> padres = red.getPadres(nombre);

            objetoNodo.put("padres", new JSONArray(padres));

            objetoNodo.put("cpt", exportarCPT(red, nombre));

            nodos.put(objetoNodo);
        }

        documento.put("nodos", nodos);

        return documento.toString(4);
    }

    private static JSONArray exportarCPT(RedBayesiana red, String nombre) throws JSONException {

        TablaCPT tabla = red.getCPT(nombre);

        List<String> padres = red.getPadres(nombre);

        JSONArray filas = new JSONArray();

        for (int i = 0; i < tabla.cantidadFilas(); i++) {

            List<String> combinacion = new ArrayList<>();

            int indice = i;

            for (int j = padres.size() - 1; j >= 0; j--) {

                List<String> estados = red.getNodo(padres.get(j)).getEstados();

                int posicion = indice % estados.size();

                combinacion.add(0, estados.get(posicion));

                indice /= estados.size();
            }

            double[] probabilidades = tabla.getProbabilidades(combinacion);

            JSONObject fila = new JSONObject();

            fila.put("estadosPadres", new JSONArray(combinacion));

            JSONArray valores = new JSONArray();

            for (double probabilidad : probabilidades) {

                valores.put(probabilidad);
            }

            fila.put("probabilidades", valores);

            filas.put(fila);
        }

        return filas;
    }
    public static RedBayesiana importar(String contenido) throws JSONException {

        if (contenido == null || contenido.trim().isEmpty()) {

            throw new IllegalArgumentException("Archivo vacio");
        }

        JSONObject documento = new JSONObject(contenido);

        if (!FORMATO.equals(documento.get("formato"))) {

            throw new IllegalArgumentException("Formato JSON incompatible");
        }

        JSONArray nodos = documento.getJSONArray("nodos");

        if (nodos.length() < 3 || nodos.length() > 10) {

            throw new IllegalArgumentException("La red debe contener entre 3 y 10 nodos");
        }

        RedBayesiana red = new RedBayesiana();

        // Primera etapa: reconstruir nodos y estados.

        for (int i = 0; i < nodos.length(); i++) {

            JSONObject objeto = nodos.getJSONObject(i);

            String nombre = leerTexto(objeto.get("nombre"));

            List<String> estados = leerLista(objeto.getJSONArray("estados"));

            if (estados.size() < 2) {

                throw new IllegalArgumentException("Cada nodo requiere al menos dos estados");
            }

            NodoBayesiano nodo = new NodoBayesiano(nombre);

            for (String estado : estados) {

                nodo.agregarEstado(estado);
            }

            red.agregarNodo(nodo);
        }

        // Segunda etapa: reconstruir arcos.

        for (int i = 0; i < nodos.length(); i++) {

            JSONObject objeto = nodos.getJSONObject(i);

            String hijo = leerTexto(objeto.get("nombre"));

            List<String> padres = leerLista(objeto.getJSONArray("padres"));

            for (String padre : padres) {

                red.agregarArco(padre, hijo);
            }
        }

        // Tercera etapa: reconstruir tablas CPT.

        for (int i = 0; i < nodos.length(); i++) {

            JSONObject objeto = nodos.getJSONObject(i);

            String nombre = leerTexto(objeto.get("nombre"));

            importarCPT(red, nombre, objeto.getJSONArray("cpt"));
        }

        if (!red.todasCPTCompletas()) {

            throw new IllegalArgumentException("El archivo contiene CPT incompletas");
        }

        return red;
    }
    private static void importarCPT(RedBayesiana red, String nombre, JSONArray filas) throws JSONException {

        TablaCPT tabla = red.crearCPT(nombre);

        if (filas.length() != tabla.cantidadFilas()) {

            throw new IllegalArgumentException("Cantidad de filas CPT incorrecta: " + nombre);
        }

        Set<List<String>> registradas = new HashSet<>();

        for (int i = 0; i < filas.length(); i++) {

            JSONObject fila = filas.getJSONObject(i);

            JSONArray estadosJSON = fila.getJSONArray("estadosPadres");

            List<String> combinacion = new ArrayList<>();

            for (int j = 0; j < estadosJSON.length(); j++) {

                combinacion.add(leerTexto(estadosJSON.get(j)));
            }

            if (!registradas.add(combinacion)) {

                throw new IllegalArgumentException("Fila CPT duplicada: " + nombre);
            }

            JSONArray valores = fila.getJSONArray("probabilidades");

            double[] probabilidades = new double[valores.length()];

            for (int j = 0; j < valores.length(); j++) {

                Object valor = valores.get(j);

                if (!(valor instanceof Number)) {

                    throw new IllegalArgumentException("Probabilidad no numerica");
                }

                probabilidades[j] = ((Number) valor).doubleValue();
            }

            tabla.agregarProbabilidades(combinacion, probabilidades);
        }

        if (!tabla.esCompleta()) {

            throw new IllegalArgumentException("CPT incompleta: " + nombre);
        }
    }

    private static String leerTexto(Object valor) {

        if (!(valor instanceof String)) {

            throw new IllegalArgumentException("Se esperaba una cadena de texto");
        }

        String texto = (String) valor;

        if (texto.trim().isEmpty() || !texto.equals(texto.trim())) {

            throw new IllegalArgumentException("Texto invalido");
        }

        return texto;
    }

    private static List<String> leerLista(JSONArray arreglo) throws JSONException {

        List<String> elementos = new ArrayList<>();

        for (int i = 0; i < arreglo.length(); i++) {

            String elemento = leerTexto(arreglo.get(i));

            if (elementos.contains(elemento)) {

                throw new IllegalArgumentException("Elemento duplicado: " + elemento);
            }

            elementos.add(elemento);
        }

        return elementos;
    }
}