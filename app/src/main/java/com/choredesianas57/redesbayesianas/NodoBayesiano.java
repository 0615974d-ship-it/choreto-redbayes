package com.choredesianas57.redesbayesianas;

import java.util.ArrayList;
import java.util.List;

public class NodoBayesiano {
    private final String nombre;
    private final List<String> estados;

    public NodoBayesiano(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nodo debe tener un nombre");
        }
        this.nombre = nombre.trim();
        this.estados = new ArrayList<>();
    }

    public void agregarEstado(String estado) {

        if (estado == null || estado.trim().isEmpty()) {
            throw new IllegalArgumentException("El estado no puede estar vacío");
        }

        String nuevoEstado = estado.trim();

        if (estados.contains(nuevoEstado)) {
            throw new IllegalArgumentException("El estado ya existe");
        }

        estados.add(nuevoEstado);
    }

    public String getNombre() {

        return nombre;
    }

    public List<String> getEstados() {

        return new ArrayList<>(estados);
    }
}