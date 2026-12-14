package com.choredesianas57.redesbayesianas;

public class MotorHMM {
    private final ModeloHMM modelo;

    public MotorHMM(ModeloHMM modelo) {
        if (modelo == null) {
            throw new IllegalArgumentException("El modelo no puede ser nulo");
        }
        this.modelo = modelo;
    }

    private int[] convertirSecuencia(String[] secuencia) {
        if (secuencia == null || secuencia.length == 0) {
            throw new IllegalArgumentException("Introduce una secuencia de observaciones");
        }
        int[] indices = new int[secuencia.length];
        for (int t = 0; t < secuencia.length; t++) {
            indices[t] = modelo.indiceObservacion(secuencia[t]);
        }
        return indices;
    }

    public double[][] calcularForward(String[] secuencia) {
        int[] observaciones = convertirSecuencia(secuencia);
        int N = modelo.cantidadEstados();
        int T = observaciones.length;
        double[][] alfa = new double[T][N];

        // 1. Inicializacion
        for (int i = 0; i < N; i++) {
            alfa[0][i] = modelo.getInicial(i) * modelo.getEmision(i, observaciones[0]);
        }

        // 2. Recursion
        for (int t = 1; t < T; t++) {
            for (int j = 0; j < N; j++) {
                double suma = 0.0;
                for (int i = 0; i < N; i++) {
                    suma += alfa[t - 1][i] * modelo.getTransicion(i, j);
                }
                alfa[t][j] = suma * modelo.getEmision(j, observaciones[t]);
            }
        }
        return alfa;
    }

    public double probabilidadForward(String[] secuencia) {
        double[][] alfa = calcularForward(secuencia);
        double probabilidad = 0.0;
        int ultimaFila = alfa.length - 1;
        for (double valor : alfa[ultimaFila]) {
            probabilidad += valor;
        }
        return probabilidad;
    }
    public double[][] calcularBackward(String[] secuencia) {
        int[] observaciones = convertirSecuencia(secuencia);
        int N = modelo.cantidadEstados();
        int T = observaciones.length;
        double[][] beta = new double[T][N];

        // 1. Inicializacion
        for (int i = 0; i < N; i++) {
            beta[T - 1][i] = 1.0;
        }

        // 2. Recursion hacia atras
        for (int t = T - 2; t >= 0; t--) {
            for (int i = 0; i < N; i++) {
                double suma = 0.0;
                for (int j = 0; j < N; j++) {
                    suma += modelo.getTransicion(i, j) * modelo.getEmision(j, observaciones[t + 1]) * beta[t + 1][j];
                }
                beta[t][i] = suma;
            }
        }
        return beta;
    }
    public double probabilidadBackward(String[] secuencia) {
        double[][] beta = calcularBackward(secuencia);
        int primeraObservacion = modelo.indiceObservacion(secuencia[0]);
        double probabilidad = 0.0;
        for (int i = 0; i < modelo.cantidadEstados(); i++) {
            probabilidad += modelo.getInicial(i) * modelo.getEmision(i, primeraObservacion) * beta[0][i];
        }
        return probabilidad;
    }
}