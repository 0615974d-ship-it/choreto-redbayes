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
    private final Map<String, TablaCPT> tablasCPT = new LinkedHashMap<>();

    public RedBayesiana() {
        this.nodos = new LinkedHashMap<>();
        this.padres = new LinkedHashMap<>();
    }

    public void agregarNodo(NodoBayesiano nodo) {
        if (nodo == null) {
            throw new IllegalArgumentException("El nodo no puede ser nulo");
        }
        if (nodos.containsKey(nodo.getNombre())) {
            throw new IllegalArgumentException("El nodo ya existe");
        }
        if (nodos.size() >= 10) {
            throw new IllegalArgumentException("La red admite máximo 10 nodos");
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
        if (!nodos.containsKey(padre) || !nodos.containsKey(hijo)) {
            throw new IllegalArgumentException("Los nodos deben existir");
        }
        if (padre.equals(hijo)) {
            throw new IllegalArgumentException("Un nodo no puede ser su propio padre");
        }
        if (padres.get(hijo).contains(padre)) {
            throw new IllegalArgumentException("El arco ya existe");
        }
        if (esAncestro(hijo, padre, new HashSet<>())) {
            throw new IllegalArgumentException("El arco genera un ciclo");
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
            throw new IllegalArgumentException("El nodo no existe");
        }
        return new ArrayList<>(padres.get(nombre));
    }

    private List<NodoBayesiano> obtenerPadresCPT(String nombreNodo) {
        List<NodoBayesiano> padresCPT = new ArrayList<>();
        for (String nombrePadre : getPadres(nombreNodo)) {
            NodoBayesiano padre = getNodo(nombrePadre);
            padresCPT.add(padre);
        }
        return padresCPT;
    }

    public TablaCPT crearCPT(String nombreNodo) {
        NodoBayesiano nodo = getNodo(nombreNodo);
        if (nodo == null) {
            throw new IllegalArgumentException("El nodo no existe");
        }
        List<NodoBayesiano> padresCPT = obtenerPadresCPT(nombreNodo);
        if (nodo.getEstados().isEmpty()) {
            throw new IllegalStateException("El nodo no tiene estados");
        }
        for (NodoBayesiano padre : padresCPT) {
            if (padre.getEstados().isEmpty()) {
                throw new IllegalStateException("Un padre no tiene estados");
            }
        }
        TablaCPT cpt = new TablaCPT(nodo, padresCPT);
        tablasCPT.put(nombreNodo, cpt);
        return cpt;
    }

    public TablaCPT getCPT(String nombreNodo) {
        NodoBayesiano nodo = getNodo(nombreNodo);
        if (nodo == null) {
            throw new IllegalArgumentException("El nodo no existe");
        }
        TablaCPT cpt = tablasCPT.get(nombreNodo);
        if (cpt == null) {
            throw new IllegalStateException("El nodo no tiene una CPT");
        }
        if (!cpt.coincideEstructura(nodo, obtenerPadresCPT(nombreNodo))) {
            throw new IllegalStateException("La estructura de la CPT cambio");
        }
        return cpt;
    }

    public boolean todasCPTCompletas() {
        if (nodos.isEmpty()) {
            return false;
        }
        for (NodoBayesiano nodo : nodos.values()) {
            String nombre = nodo.getNombre();
            TablaCPT cpt = tablasCPT.get(nombre);
            if (cpt == null) {
                return false;
            }
            if (!cpt.coincideEstructura(nodo, obtenerPadresCPT(nombre))) {
                return false;
            }
            if (!cpt.esCompleta()) {
                return false;
            }
        }
        return true;
    }

    public RedBayesiana editarNodo(String nombreAnterior, String nombreNuevo, List<String> estadosNuevos) {

        NodoBayesiano anterior = getNodo(nombreAnterior);

        if (anterior == null) {

            throw new IllegalArgumentException("El nodo no existe");
        }

        NodoBayesiano editado = new NodoBayesiano(nombreNuevo);

        nombreNuevo = editado.getNombre();

        if (!nombreAnterior.equals(nombreNuevo) && nodos.containsKey(nombreNuevo)) {

            throw new IllegalArgumentException("El nombre ya existe");
        }

        if (estadosNuevos == null || estadosNuevos.size() < 2) {

            throw new IllegalArgumentException("Introduce al menos dos estados");
        }

        for (String estado : estadosNuevos) {

            editado.agregarEstado(estado);
        }

        boolean cambioEstados = !anterior.getEstados().equals(editado.getEstados());

        RedBayesiana nuevaRed = new RedBayesiana();

        // Reconstruir los nodos.

        for (NodoBayesiano original : getNodos()) {

            if (original.getNombre().equals(nombreAnterior)) {

                nuevaRed.agregarNodo(editado);

            } else {

                NodoBayesiano copia = new NodoBayesiano(original.getNombre());

                for (String estado : original.getEstados()) {

                    copia.agregarEstado(estado);
                }

                nuevaRed.agregarNodo(copia);
            }
        }

        // Reconstruir los arcos.

        for (NodoBayesiano original : getNodos()) {

            String hijo = original.getNombre();

            String hijoNuevo = hijo.equals(nombreAnterior) ? nombreNuevo : hijo;

            for (String padre : getPadres(hijo)) {

                String padreNuevo = padre.equals(nombreAnterior) ? nombreNuevo : padre;

                nuevaRed.agregarArco(padreNuevo, hijoNuevo);
            }
        }

        // Conservar las CPT que siguen siendo validas.

        for (NodoBayesiano original : getNodos()) {

            String nombre = original.getNombre();

            boolean afectado = cambioEstados && (nombre.equals(nombreAnterior) || getPadres(nombre).contains(nombreAnterior));

            if (afectado) {

                continue;
            }

            TablaCPT tablaOriginal;

            try {

                tablaOriginal = getCPT(nombre);

            } catch (IllegalStateException error) {

                continue;
            }

            String destino = nombre.equals(nombreAnterior) ? nombreNuevo : nombre;

            TablaCPT tablaNueva = nuevaRed.crearCPT(destino);

            tablaOriginal.copiarFilasA(tablaNueva);
        }

        return nuevaRed;
    }

    public void eliminarArco(String padre, String hijo) {

        List<String> lista = padres.get(hijo);

        if (lista == null || !lista.remove(padre)) {

            throw new IllegalArgumentException("El arco no existe");
        }

        tablasCPT.remove(hijo);
    }

    public void reemplazarArco(String padreAnterior, String hijoAnterior, String padreNuevo, String hijoNuevo) {

        List<String> lista = padres.get(hijoAnterior);

        if (lista == null || !lista.contains(padreAnterior)) {

            throw new IllegalArgumentException("El arco original no existe");
        }

        if (padreAnterior.equals(padreNuevo) && hijoAnterior.equals(hijoNuevo)) {

            return;
        }

        int posicion = lista.indexOf(padreAnterior);

        lista.remove(posicion);

        try {

            agregarArco(padreNuevo, hijoNuevo);

        } catch (IllegalArgumentException error) {

            lista.add(posicion, padreAnterior);

            throw error;
        }

        tablasCPT.remove(hijoAnterior);

        tablasCPT.remove(hijoNuevo);
    }
}