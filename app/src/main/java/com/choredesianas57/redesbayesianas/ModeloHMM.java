package com.choredesianas57.redesbayesianas;

public class ModeloHMM {
    private final String[] estados;
    private final String[] observaciones;
    private final double[][] transicion;
    private final double[][] emision;
    private final double[] inicial;

    public ModeloHMM(String[] estados, String[] observaciones, double[][] transicion, double[][] emision, double[] inicial) {
        validarNombres(estados);
        validarNombres(observaciones);
        validarMatriz(transicion, estados.length, estados.length);
        validarMatriz(emision, estados.length, observaciones.length);
        validarDistribucion(inicial, estados.length);
        this.estados = estados.clone();
        this.observaciones = observaciones.clone();
        this.transicion = copiarMatriz(transicion);
        this.emision = copiarMatriz(emision);
        this.inicial = inicial.clone();
    }

    private void validarNombres(String[] nombres) {
        if (nombres == null || nombres.length == 0) {throw new IllegalArgumentException("Debe existir al menos un elemento");
        }
        for (int i = 0; i < nombres.length; i++) {
            if (nombres[i] == null ||
                    nombres[i].trim().isEmpty()) {
                throw new IllegalArgumentException("Nombre invalido");
            }
            for (int j = 0; j < i; j++) {
                if (nombres[i].equals(nombres[j])) {
                    throw new IllegalArgumentException("Nombre duplicado");
                }
            }
        }
    }

    private void validarMatriz(double[][] matriz, int filas, int columnas) {
        if (matriz == null || matriz.length != filas) {
            throw new IllegalArgumentException("Dimension incorrecta de la matriz");
        }
        for (double[] fila : matriz) {
            validarDistribucion(fila, columnas);
        }
    }

    private void validarDistribucion(double[] valores, int cantidad) {
        if (valores == null || valores.length != cantidad) {
            throw new IllegalArgumentException("Cantidad incorrecta de probabilidades");
        }
        double suma = 0;
        for (double valor : valores) {
            if (Double.isNaN(valor) || Double.isInfinite(valor) || valor < 0 || valor > 1) {
                throw new IllegalArgumentException("Probabilidad invalida");
            }
            suma += valor;
        }
        if (Math.abs(suma - 1.0) > 1e-9) {
            throw new IllegalArgumentException("Las probabilidades deben sumar 1");
        }
    }

    private double[][] copiarMatriz(double[][] matriz) {
        double[][] copia = new double[matriz.length][];
        for (int i = 0; i < matriz.length; i++) {
            copia[i] = matriz[i].clone();
        }
        return copia;
    }

    public String[] getEstados() {
        return estados.clone();
    }

    public String[] getObservaciones() {
        return observaciones.clone();
    }

    public int cantidadEstados() {
        return estados.length;
    }

    public double getTransicion(int origen, int destino) {
        return transicion[origen][destino];
    }

    public double getEmision(int estado, int observacion) {
        return emision[estado][observacion];
    }

    public double getInicial(int estado) {
        return inicial[estado];
    }

    public int indiceObservacion(String observacion) {
        for (int i = 0; i < observaciones.length; i++) {
            if (observaciones[i].equals(observacion)) {
                return i;
            }
        }
        throw new IllegalArgumentException("Observacion desconocida: " + observacion);
    }
}