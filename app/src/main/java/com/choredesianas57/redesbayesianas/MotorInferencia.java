package com.choredesianas57.redesbayesianas;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class MotorInferencia {

    private final RedBayesiana red;

    public MotorInferencia(RedBayesiana red) {

        if (red == null) {
            throw new IllegalArgumentException("La red no puede ser nula");
        }

        this.red = red;
    }

    private void validarConsulta(String consulta, Map<String, String> evidencia) {

        if (consulta == null || red.getNodo(consulta) == null) {

            throw new IllegalArgumentException("Variable de consulta inexistente");
        }

        if (evidencia == null) {
            throw new IllegalArgumentException("La evidencia no puede ser nula");
        }

        for (Map.Entry<String, String> entrada : evidencia.entrySet()) {

            NodoBayesiano nodo = red.getNodo(entrada.getKey());

            if (nodo == null) {
                throw new IllegalArgumentException("Variable de evidencia inexistente: " + entrada.getKey());
            }

            if (!nodo.getEstados().contains(entrada.getValue())) {

                throw new IllegalArgumentException("Estado de evidencia invalido: " + entrada.getValue());
            }
        }

        if (!red.todasCPTCompletas()) {
            throw new IllegalStateException("La red tiene CPT incompletas");
        }
    }

    private List<Factor> crearFactores(Map<String, String> evidencia) {

        List<Factor> factores = new ArrayList<>();

        for (NodoBayesiano nodo : red.getNodos()) {

            Factor factor = Factor.desdeCPT(red, nodo.getNombre());

            for (Map.Entry<String, String> entrada : evidencia.entrySet()) {

                if (factor.getVariables().contains(entrada.getKey())) {

                    factor = factor.reducir(entrada.getKey(), entrada.getValue());
                }
            }

            factores.add(factor);
        }

        return factores;
    }

    private Factor multiplicarFactores(List<Factor> factores) {

        if (factores.isEmpty()) {
            throw new IllegalStateException("No existen factores para multiplicar");
        }

        Factor resultado = factores.get(0);

        for (int i = 1; i < factores.size(); i++) {

            resultado = resultado.multiplicar(factores.get(i));
        }

        return resultado;
    }

    private void eliminarVariable(List<Factor> factores, String variable) {

        List<Factor> relacionados = new ArrayList<>();

        for (Factor factor : factores) {

            if (factor.getVariables().contains(variable)) {

                relacionados.add(factor);
            }
        }

        if (relacionados.isEmpty()) {
            return;
        }

        Factor producto = multiplicarFactores(relacionados);

        Factor reducido = producto.marginalizar(variable);

        factores.removeAll(relacionados);

        factores.add(reducido);
    }

    public Map<String, Double> consultar(String consulta, Map<String, String> evidencia) {

        validarConsulta(consulta, evidencia);

        List<Factor> factores = crearFactores(evidencia);

        for (NodoBayesiano nodo : red.getNodos()) {

            String variable = nodo.getNombre();

            if (!variable.equals(consulta) && !evidencia.containsKey(variable)) {

                eliminarVariable(factores, variable);
            }
        }

        Factor resultado = multiplicarFactores(factores);

        Factor normalizado = resultado.normalizar();

        Map<String, Double> probabilidades = new LinkedHashMap<>();

        NodoBayesiano nodoConsulta = red.getNodo(consulta);

        if (evidencia.containsKey(consulta)) {

            String observado = evidencia.get(consulta);

            for (String estado : nodoConsulta.getEstados()) {

                probabilidades.put(estado, estado.equals(observado) ? 1.0 : 0.0);
            }

        } else {

            for (String estado : nodoConsulta.getEstados()) {

                probabilidades.put(estado, normalizado.getValor(Arrays.asList(estado)));
            }
        }

        return probabilidades;
    }

    public Map<String, Double> consultar(String consulta) {

        return consultar(consulta, new LinkedHashMap<>());
    }

    public Factor consultarConjunta(List<String> consultas, Map<String, String> evidencia) {

        if (red.cantidadNodos() < 3) {

            throw new IllegalStateException("Registra al menos tres nodos");
        }

        if (consultas == null || consultas.isEmpty()) {

            throw new IllegalArgumentException("Selecciona al menos una variable de consulta");
        }

        if (evidencia == null) {

            throw new IllegalArgumentException("Evidencia invalida");
        }

        if (!red.todasCPTCompletas()) {

            throw new IllegalStateException("Completa todas las tablas CPT");
        }

        List<String> objetivos = new ArrayList<>();

        for (String nombre : consultas) {

            if (red.getNodo(nombre) == null) {

                throw new IllegalArgumentException("Variable inexistente: " + nombre);
            }

            if (objetivos.contains(nombre)) {

                throw new IllegalArgumentException("Consulta duplicada: " + nombre);
            }

            if (evidencia.containsKey(nombre)) {

                throw new IllegalArgumentException("Una consulta no puede ser evidencia");
            }

            objetivos.add(nombre);
        }

        for (Map.Entry<String, String> entrada : evidencia.entrySet()) {

            NodoBayesiano nodo = red.getNodo(entrada.getKey());

            if (nodo == null || !nodo.getEstados().contains(entrada.getValue())) {

                throw new IllegalArgumentException("Evidencia invalida: " + entrada.getKey());
            }
        }

        List<Factor> factores = new ArrayList<>();

        for (NodoBayesiano nodo : red.getNodos()) {

            Factor factor = Factor.desdeCPT(red, nodo.getNombre());

            for (Map.Entry<String, String> entrada : evidencia.entrySet()) {

                if (factor.getVariables().contains(entrada.getKey())) {

                    factor = factor.reducir(entrada.getKey(), entrada.getValue());
                }
            }

            factores.add(factor);
        }

        for (NodoBayesiano nodo : red.getNodos()) {

            String variable = nodo.getNombre();

            if (objetivos.contains(variable) || evidencia.containsKey(variable)) {

                continue;
            }

            List<Factor> involucrados = new ArrayList<>();

            for (Factor factor : factores) {

                if (factor.getVariables().contains(variable)) {

                    involucrados.add(factor);
                }
            }

            if (!involucrados.isEmpty()) {

                Factor producto = involucrados.get(0);

                for (int i = 1; i < involucrados.size(); i++) {

                    producto = producto.multiplicar(involucrados.get(i));
                }

                factores.removeAll(involucrados);

                factores.add(producto.marginalizar(variable));
            }
        }

        Factor resultado = factores.get(0);

        for (int i = 1; i < factores.size(); i++) {

            resultado = resultado.multiplicar(factores.get(i));
        }

        return resultado.normalizar();
    }
}