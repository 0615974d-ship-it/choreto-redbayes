package com.choredesianas57.redesbayesianas;

import android.text.TextUtils;

import java.util.ArrayList;
import java.util.List;

public class ReporteRed {

    public static String generar(RedBayesiana red, String resultadoConsulta) {

        if (red.cantidadNodos() < 3 || red.cantidadNodos() > 10) {

            throw new IllegalStateException("La red debe contener entre 3 y 10 nodos");
        }

        if (!red.todasCPTCompletas()) {

            throw new IllegalStateException("Completa todas las tablas CPT");
        }

        StringBuilder html = new StringBuilder();

        html.append("<html><head>");
        html.append("<meta charset='UTF-8'>");

        html.append("<style>");
        html.append("body{font-family:sans-serif;font-size:12pt;}");
        html.append("h1{color:#17365D;}");
        html.append("h2{color:#245A81;border-bottom:1px solid #aaa;}");
        html.append("p{overflow-wrap:break-word;}");
        html.append("</style>");

        html.append("</head><body>");

        html.append("<h1>choredesianas57</h1>");

        html.append("<p>Reporte de red bayesiana</p>");

        html.append("<p>Metodo: Eliminacion de variables</p>");

        html.append("<h2>1. Nodos y estados</h2>");

        html.append("<p>Cantidad de nodos: ").append(red.cantidadNodos()).append("</p>");

        for (NodoBayesiano nodo : red.getNodos()) {

            parrafo(html, nodo.getNombre() + ": " + nodo.getEstados());
        }

        html.append("<h2>2. Relaciones dirigidas</h2>");

        int cantidadArcos = 0;

        for (NodoBayesiano nodo : red.getNodos()) {

            String hijo = nodo.getNombre();

            for (String padre : red.getPadres(hijo)) {

                parrafo(html, padre + " → " + hijo);

                cantidadArcos++;
            }
        }

        parrafo(html, "Total de arcos: " + cantidadArcos);

        html.append("<h2>3. Tablas de probabilidad</h2>");

        for (NodoBayesiano nodo : red.getNodos()) {

            agregarCPT(html, red, nodo);
        }

        html.append("<h2>4. Resultados de la consulta</h2>");

        if (resultadoConsulta == null || resultadoConsulta.trim().isEmpty()) {

            parrafo(html, "No se realizo una consulta.");

        } else {

            for (String linea : resultadoConsulta.split("\n")) {

                if (!linea.trim().isEmpty()) {

                    parrafo(html, linea);
                }
            }
        }

        html.append("</body></html>");

        return html.toString();
    }

    private static void agregarCPT(StringBuilder html, RedBayesiana red, NodoBayesiano nodo) {

        String nombre = nodo.getNombre();

        List<String> padres = red.getPadres(nombre);

        List<String> estadosNodo = nodo.getEstados();

        TablaCPT tabla = red.getCPT(nombre);

        html.append("<h3>CPT: ").append(TextUtils.htmlEncode(nombre)).append("</h3>");

        parrafo(html, "Padres: " + padres);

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

            StringBuilder fila = new StringBuilder();

            if (padres.isEmpty()) {

                fila.append("Sin padres");

            } else {

                for (int j = 0; j < padres.size(); j++) {

                    fila.append(padres.get(j)).append("=").append(combinacion.get(j)).append(" ");
                }
            }

            fila.append(" | ");

            for (int j = 0; j < probabilidades.length; j++) {

                fila.append("P(").append(estadosNodo.get(j)).append(")=").append(probabilidades[j]).append(" ");
            }

            parrafo(html, fila.toString());
        }
    }

    private static void parrafo(StringBuilder html, String texto) {

        html.append("<p>").append(TextUtils.htmlEncode(texto)).append("</p>");
    }
}