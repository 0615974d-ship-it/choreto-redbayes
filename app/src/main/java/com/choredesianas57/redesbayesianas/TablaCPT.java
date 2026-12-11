package com.choredesianas57.redesbayesianas;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.LinkedHashMap;

public class TablaCPT {

    private final NodoBayesiano nodo;
    private final List<NodoBayesiano> padres;
    private final Map<List<String>, double[]> probabilidades;
    private final List<List<String>> estadosOriginales;

    public TablaCPT(NodoBayesiano nodo, List<NodoBayesiano> padres) {
        if (nodo == null) {
            throw new IllegalArgumentException("El nodo no puede ser nulo");
        }
        if (padres == null) {
            throw new IllegalArgumentException("La lista de padres no puede ser nula");
        }
        List<String> nombresPadres = new ArrayList<>();
        for (NodoBayesiano padre : padres) {
            if (padre == null) {
                throw new IllegalArgumentException("Un padre no puede ser nulo");
            }
            if (padre.getNombre().equals(nodo.getNombre())) {
                throw new IllegalArgumentException("Un nodo no puede ser su propio padre");
            }
            if (nombresPadres.contains(padre.getNombre())) {
                throw new IllegalArgumentException("No se permiten padres duplicados");
            }
            nombresPadres.add(padre.getNombre());
        }
        this.nodo = nodo;
        this.padres = new ArrayList<>(padres);
        this.probabilidades = new LinkedHashMap<>();
        this.estadosOriginales = copiarEstados();
    }

    public int cantidadFilas() {
        int filas = 1;
        for (NodoBayesiano padre : padres) {
            filas = filas * padre.getEstados().size();
        }
        return filas;
    }

    public int cantidadColumnas() {
        return nodo.getEstados().size();
    }

    public int cantidadProbabilidades() {
        return cantidadFilas() * cantidadColumnas();
    }

    public void agregarProbabilidades(List<String> estadosPadres, double[] valores) {
        if (estadosPadres == null || valores == null) {
            throw new IllegalArgumentException("Los parametros no pueden ser nulos");
        }
        if (estadosPadres.size() != padres.size()) {
            throw new IllegalArgumentException("Cantidad incorrecta de estados de padres");
        }
        for (int i = 0; i < padres.size(); i++) {
            NodoBayesiano padre = padres.get(i);
            String estado = estadosPadres.get(i);
            if (!padre.getEstados().contains(estado)) {
                throw new IllegalArgumentException("Estado invalido para el padre");
            }
        }
        if (cantidadColumnas() == 0 || valores.length != cantidadColumnas()) {
            throw new IllegalArgumentException("Cantidad incorrecta de probabilidades");
        }
        double suma = 0.0;
        for (double valor : valores) {
            if (Double.isNaN(valor) || Double.isInfinite(valor) || valor < 0.0 || valor > 1.0) {
                throw new IllegalArgumentException("Probabilidad invalida");
            }
            suma = suma + valor;
        }
        if (Math.abs(suma - 1.0) > 1e-9) {
            throw new IllegalArgumentException("Las probabilidades deben sumar 1");
        }
        probabilidades.put(new ArrayList<>(estadosPadres), valores.clone());
    }

    public double[] getProbabilidades(List<String> estadosPadres) {
        if (estadosPadres == null) {
            throw new IllegalArgumentException("Los estados de padres no pueden ser nulos");
        }
        if (estadosPadres.size() != padres.size()) {
            throw new IllegalArgumentException("Cantidad incorrecta de estados de padres");
        }
        for (int i = 0; i < padres.size(); i++) {
            if (!padres.get(i).getEstados().contains(estadosPadres.get(i))) {
                throw new IllegalArgumentException("Estado invalido para el padre");
            }
        }
        double[] valores = probabilidades.get(estadosPadres);
        if (valores == null) {
            throw new IllegalStateException("La fila de probabilidades no existe");
        }
        return valores.clone();
    }

    public double getProbabilidad(List<String> estadosPadres, String estadoNodo) {
        int indice = nodo.getEstados().indexOf(estadoNodo);
        if (indice == -1) {
            throw new IllegalArgumentException("Estado invalido para el nodo");
        }
        double[] valores = getProbabilidades(estadosPadres);
        return valores[indice];
    }

    public int cantidadFilasRegistradas() {
        return probabilidades.size();
    }

    public boolean esCompleta() {
        if (!estadosOriginales.equals(copiarEstados())) {
            return false;
        }
        int filasEsperadas = cantidadFilas();
        int columnasEsperadas = cantidadColumnas();
        if (filasEsperadas <= 0 || columnasEsperadas <= 0) {
            return false;
        }
        if (cantidadFilasRegistradas() != filasEsperadas) {
            return false;
        }
        for (Map.Entry<List<String>, double[]> fila : probabilidades.entrySet()) {
            List<String> estadosPadres = fila.getKey();
            double[] valores = fila.getValue();
            if (estadosPadres.size() != padres.size()) {
                return false;
            }
            for (int i = 0; i < padres.size(); i++) {
                if (!padres.get(i).getEstados().contains(estadosPadres.get(i))) {
                    return false;
                }
            }
            if (valores.length != columnasEsperadas) {
                return false;
            }
        }
        return true;
    }

    private List<List<String>> copiarEstados() {
        List<List<String>> estados = new ArrayList<>();
        estados.add(new ArrayList<>(nodo.getEstados()));
        for (NodoBayesiano padre : padres) {
            estados.add(new ArrayList<>(padre.getEstados()));
        }
        return estados;
    }

    public boolean coincideEstructura(NodoBayesiano nodoActual,List<NodoBayesiano> padresActuales) {
        return nodo == nodoActual &&
                padres.equals(padresActuales) &&
                estadosOriginales.equals(copiarEstados());
    }

    void copiarFilasA(TablaCPT destino) {

        for (Map.Entry<List<String>, double[]> fila : probabilidades.entrySet()) {

            destino.agregarProbabilidades(fila.getKey(), fila.getValue());
        }
    }
}