package com.choredesianas57.redesbayesianas;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.LinkedHashMap;

public class Factor {

    private final List<String> variables;

    private final Map<String, List<String>> estados;

    private final Map<List<String>, Double> valores;

    public Factor(List<String> variables, Map<String, List<String>> estados) {

        if (variables == null || estados == null) {
            throw new IllegalArgumentException("Las variables y los estados no pueden ser nulos");
        }

        this.variables = new ArrayList<>();
        this.estados = new LinkedHashMap<>();
        this.valores = new LinkedHashMap<>();

        for (String variable : variables) {

            if (variable == null || variable.trim().isEmpty()) {
                throw new IllegalArgumentException("Nombre de variable invalido");
            }

            if (this.variables.contains(variable)) {
                throw new IllegalArgumentException("Variable duplicada: " + variable);
            }

            List<String> estadosVariable = estados.get(variable);

            if (estadosVariable == null || estadosVariable.isEmpty()) {
                throw new IllegalArgumentException("La variable no tiene estados: " + variable);
            }

            List<String> copiaEstados = new ArrayList<>();

            for (String estado : estadosVariable) {

                if (estado == null || estado.trim().isEmpty()) {
                    throw new IllegalArgumentException("Estado invalido en: " + variable);
                }

                if (copiaEstados.contains(estado)) {
                    throw new IllegalArgumentException("Estado duplicado: " + estado);
                }

                copiaEstados.add(estado);
            }

            this.variables.add(variable);
            this.estados.put(variable, copiaEstados);
        }

        if (estados.size() != this.variables.size()) {
            throw new IllegalArgumentException("El mapa contiene variables adicionales");
        }
    }

    public List<String> getVariables() {
        return new ArrayList<>(variables);
    }

    public List<String> getEstados(String variable) {

        if (!estados.containsKey(variable)) {
            throw new IllegalArgumentException("Variable inexistente: " + variable);
        }

        return new ArrayList<>(estados.get(variable));
    }

    public int cantidadCombinaciones() {

        int cantidad = 1;

        for (String variable : variables) {

            int cantidadEstados = estados.get(variable).size();

            if (cantidad > Integer.MAX_VALUE / cantidadEstados) {
                throw new ArithmeticException("Demasiadas combinaciones");
            }

            cantidad *= cantidadEstados;
        }

        return cantidad;
    }

    private void validarCombinacion(List<String> combinacion) {

        if (combinacion == null) {
            throw new IllegalArgumentException("La combinacion no puede ser nula");
        }

        if (combinacion.size() != variables.size()) {
            throw new IllegalArgumentException("Cantidad incorrecta de estados");
        }

        for (int i = 0; i < variables.size(); i++) {

            String variable = variables.get(i);
            String estado = combinacion.get(i);

            if (!estados.get(variable).contains(estado)) {
                throw new IllegalArgumentException("Estado invalido para: " + variable);
            }
        }
    }

    public void agregarValor(List<String> combinacion, double valor) {

        validarCombinacion(combinacion);

        if (Double.isNaN(valor) || Double.isInfinite(valor) || valor < 0.0) {

            throw new IllegalArgumentException("Valor del factor invalido");
        }

        valores.put(new ArrayList<>(combinacion), valor);
    }

    public double getValor(List<String> combinacion) {

        validarCombinacion(combinacion);

        Double valor = valores.get(combinacion);

        if (valor == null) {
            throw new IllegalStateException("Combinacion sin valor registrado");
        }

        return valor;
    }

    public int cantidadValoresRegistrados() {
        return valores.size();
    }

    public boolean esCompleto() {
        return cantidadValoresRegistrados() == cantidadCombinaciones();
    }

    public static Factor desdeCPT(RedBayesiana red, String nombreNodo) {

        if (red == null) {
            throw new IllegalArgumentException("La red no puede ser nula");
        }

        if (nombreNodo == null || nombreNodo.trim().isEmpty()) {

            throw new IllegalArgumentException("Nombre de nodo invalido");
        }

        NodoBayesiano nodo = red.getNodo(nombreNodo);

        if (nodo == null) {
            throw new IllegalArgumentException("Nodo inexistente: " + nombreNodo);
        }

        TablaCPT tabla = red.getCPT(nombreNodo);

        if (!tabla.esCompleta()) {
            throw new IllegalStateException("La CPT no esta completa");
        }

        List<String> variablesFactor = new ArrayList<>(red.getPadres(nombreNodo));

        variablesFactor.add(nombreNodo);

        Map<String, List<String>> estadosFactor = new LinkedHashMap<>();

        for (String variable : variablesFactor) {

            estadosFactor.put(variable, red.getNodo(variable).getEstados());
        }

        Factor factor = new Factor(variablesFactor, estadosFactor);

        copiarValoresCPT(tabla, factor, 0, new ArrayList<>());

        return factor;
    }

    private static void copiarValoresCPT(TablaCPT tabla, Factor factor, int indice, List<String> combinacionPadres) {

        int cantidadPadres = factor.variables.size() - 1;

        if (indice == cantidadPadres) {

            double[] probabilidades = tabla.getProbabilidades(combinacionPadres);

            String nodo = factor.variables.get(cantidadPadres);

            List<String> estadosNodo = factor.estados.get(nodo);

            for (int i = 0; i < estadosNodo.size(); i++) {

                List<String> combinacion = new ArrayList<>(combinacionPadres);

                combinacion.add(estadosNodo.get(i));

                factor.agregarValor(combinacion, probabilidades[i]);
            }

            return;
        }

        String padre = factor.variables.get(indice);

        for (String estado : factor.estados.get(padre)) {

            combinacionPadres.add(estado);

            copiarValoresCPT(tabla, factor,indice + 1, combinacionPadres);

            combinacionPadres.remove(combinacionPadres.size() - 1);
        }
    }

    public Factor reducir(String variable, String estado) {

        if (!estados.containsKey(variable)) {
            throw new IllegalArgumentException("Variable inexistente: " + variable);
        }

        if (!estados.get(variable).contains(estado)) {
            throw new IllegalArgumentException("Estado invalido: " + estado);
        }

        if (!esCompleto()) {
            throw new IllegalStateException("El factor no esta completo");
        }

        int indice = variables.indexOf(variable);

        List<String> nuevasVariables = new ArrayList<>(variables);

        nuevasVariables.remove(indice);

        Map<String, List<String>> nuevosEstados = new LinkedHashMap<>();

        for (String nuevaVariable : nuevasVariables) {

            nuevosEstados.put(nuevaVariable, estados.get(nuevaVariable));
        }

        Factor resultado = new Factor(nuevasVariables, nuevosEstados);

        for (Map.Entry<List<String>, Double> entrada : valores.entrySet()) {

            List<String> combinacion = entrada.getKey();

            if (combinacion.get(indice).equals(estado)) {

                List<String> nuevaCombinacion = new ArrayList<>(combinacion);

                nuevaCombinacion.remove(indice);

                resultado.agregarValor(nuevaCombinacion, entrada.getValue());
            }
        }

        return resultado;
    }

    public Factor multiplicar(Factor otro) {

        if (otro == null) {
            throw new IllegalArgumentException("El otro factor no puede ser nulo");
        }

        if (!esCompleto() || !otro.esCompleto()) {
            throw new IllegalStateException("Los factores deben estar completos");
        }

        List<String> nuevasVariables = new ArrayList<>(variables);

        Map<String, List<String>> nuevosEstados = new LinkedHashMap<>(estados);

        for (String variable : otro.variables) {

            if (nuevasVariables.contains(variable)) {

                List<String> estadosActuales = estados.get(variable);

                List<String> estadosOtro = otro.estados.get(variable);

                if (estadosActuales.size() != estadosOtro.size() || !estadosActuales.containsAll(estadosOtro)) {

                    throw new IllegalArgumentException("Estados incompatibles en: " + variable);
                }

            } else {

                nuevasVariables.add(variable);

                nuevosEstados.put(variable, otro.estados.get(variable));
            }
        }

        Factor resultado = new Factor(nuevasVariables, nuevosEstados);

        for (Map.Entry<List<String>, Double> entrada1 : valores.entrySet()) {

            for (Map.Entry<List<String>, Double> entrada2 : otro.valores.entrySet()) {

                if (combinacionesCompatibles(otro, entrada1.getKey(), entrada2.getKey())) {

                    List<String> combinacion = new ArrayList<>(entrada1.getKey());

                    for (int i = 0; i < otro.variables.size(); i++) {

                        String variable = otro.variables.get(i);

                        if (!variables.contains(variable)) {

                            combinacion.add(entrada2.getKey().get(i));
                        }
                    }

                    double producto = entrada1.getValue() * entrada2.getValue();

                    resultado.agregarValor(combinacion, producto);
                }
            }
        }

        return resultado;
    }

    private boolean combinacionesCompatibles(Factor otro, List<String> combinacion1, List<String> combinacion2) {

        for (int i = 0; i < variables.size(); i++) {

            String variable = variables.get(i);

            int indiceOtro = otro.variables.indexOf(variable);

            if (indiceOtro != -1) {

                String estado1 = combinacion1.get(i);

                String estado2 = combinacion2.get(indiceOtro);

                if (!estado1.equals(estado2)) {
                    return false;
                }
            }
        }

        return true;
    }

    public Factor marginalizar(String variable) {

        if (!estados.containsKey(variable)) {
            throw new IllegalArgumentException("Variable inexistente: " + variable);
        }

        if (!esCompleto()) {
            throw new IllegalStateException("El factor no esta completo");
        }

        int indice = variables.indexOf(variable);

        List<String> nuevasVariables = new ArrayList<>(variables);

        nuevasVariables.remove(indice);

        Map<String, List<String>> nuevosEstados = new LinkedHashMap<>();

        for (String nuevaVariable : nuevasVariables) {

            nuevosEstados.put(nuevaVariable, estados.get(nuevaVariable));
        }

        Factor resultado = new Factor(nuevasVariables, nuevosEstados);

        for (Map.Entry<List<String>, Double> entrada : valores.entrySet()) {

            List<String> nuevaCombinacion = new ArrayList<>(entrada.getKey());

            nuevaCombinacion.remove(indice);

            Double valorAnterior = resultado.valores.get(nuevaCombinacion);

            if (valorAnterior == null) {
                valorAnterior = 0.0;
            }

            double suma = valorAnterior + entrada.getValue();

            resultado.agregarValor(nuevaCombinacion, suma);
        }

        return resultado;
    }

    public Factor normalizar() {

        if (!esCompleto()) {
            throw new IllegalStateException("El factor no esta completo");
        }

        double suma = 0.0;

        for (double valor : valores.values()) {
            suma += valor;
        }

        if (suma <= 0.0 || Double.isNaN(suma) || Double.isInfinite(suma)) {

            throw new IllegalStateException("No se puede normalizar el factor");
        }

        Factor resultado = new Factor(variables, estados);

        for (Map.Entry<List<String>, Double> entrada : valores.entrySet()) {

            double valorNormalizado = entrada.getValue() / suma;

            resultado.agregarValor(entrada.getKey(), valorNormalizado);
        }

        return resultado;
    }

}