package com.choredesianas57.redesbayesianas;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.LinkedHashMap;
import java.util.Set;
import java.util.HashSet;

public class RedBayesiana {

    private final Map<String, NodoBayesiano> nodos;
    private final Map<String, List<String>> padres;

    public RedBayesiana() {
        this.nodos = new LinkedHashMap<>();
        this.padres = new LinkedHashMap<>();
    }

    public void agregarNodo(NodoBayesiano nodo) {

        if (nodo == null) {
            throw new IllegalArgumentException(
                    "El nodo no puede ser nulo");
        }

        if (nodos.containsKey(nodo.getNombre())) {
            throw new IllegalArgumentException(
                    "El nodo ya existe");
        }

        if (nodos.size() >= 10) {
            throw new IllegalArgumentException(
                    "La red admite máximo 10 nodos");
        }

        nodos.put(nodo.getNombre(), nodo);
        padres.put(nodo.getNombre(), new ArrayList<>());
    }

    public NodoBayesiano getNodo(String nombre) {
        return nodos.get(nombre);
    }

    public List<NodoBayesiano> getNodos() {
        return new ArrayList<>(nodos.values());
    }

    public int cantidadNodos() {
        return nodos.size();
    }

    public void agregarArco(String padre, String hijo) {

        if (!nodos.containsKey(padre) ||
                !nodos.containsKey(hijo)) {
            throw new IllegalArgumentException(
                    "Los nodos deben existir");
        }

        if (padre.equals(hijo)) {
            throw new IllegalArgumentException(
                    "Un nodo no puede ser su propio padre");
        }

        if (padres.get(hijo).contains(padre)) {
            throw new IllegalArgumentException(
                    "El arco ya existe");
        }

        if (esAncestro(hijo, padre, new HashSet<>())) {
            throw new IllegalArgumentException(
                    "El arco genera un ciclo");
        }

        padres.get(hijo).add(padre);
    }

    private boolean esAncestro(String buscado, String actual, Set<String> visitados) {

        if (actual.equals(buscado)) {
            return true;
        }

        if (!visitados.add(actual)) {
            return false;
        }

        for (String padre : padres.get(actual)) {

            if (esAncestro(buscado, padre, visitados)) {
                return true;
            }
        }

        return false;
    }

    public List<String> getPadres(String nombre) {

        if (!nodos.containsKey(nombre)) {
            throw new IllegalArgumentException(
                    "El nodo no existe");
        }

        return new ArrayList<>(padres.get(nombre));
    }

}