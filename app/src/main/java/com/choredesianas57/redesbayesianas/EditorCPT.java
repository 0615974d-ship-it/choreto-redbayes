package com.choredesianas57.redesbayesianas;

import android.app.AlertDialog;
import android.content.Context;
import android.text.InputType;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;

public class EditorCPT {

    private final Context contexto;
    private final TablaCPT tabla;
    private final String nombreNodo;
    private final List<String> estados;

    private final List<String> padres;
    private final List<List<String>> estadosPadres = new ArrayList<>();

    private final List<EditText> campos = new ArrayList<>();

    private final Runnable alCerrar;

    private TextView txtFila;
    private TextView txtCombinacion;
    private TextView txtProgreso;

    private Button btnAnterior;
    private Button btnSiguiente;

    private int filaActual = 0;

    private final int totalFilas;

    public EditorCPT(Context contexto, RedBayesiana red, String nombreNodo, Runnable alCerrar) {

        this.contexto = contexto;
        this.nombreNodo = nombreNodo;
        this.alCerrar = alCerrar;

        estados = red.getNodo(nombreNodo).getEstados();

        padres = red.getPadres(nombreNodo);

        int cantidad = 1;

        for (String padre : padres) {

            List<String> lista = red.getNodo(padre).getEstados();

            if (lista.isEmpty() || cantidad > Integer.MAX_VALUE / lista.size()) {

                throw new IllegalStateException("Cantidad de filas invalida");
            }

            estadosPadres.add(lista);

            cantidad *= lista.size();
        }

        totalFilas = cantidad;

        TablaCPT existente;

        try {

            existente = red.getCPT(nombreNodo);

        } catch (IllegalStateException error) {

            existente = red.crearCPT(nombreNodo);
        }

        tabla = existente;
    }

    public void mostrar() {

        ScrollView scroll = new ScrollView(contexto);

        LinearLayout contenido = new LinearLayout(contexto);

        contenido.setOrientation(LinearLayout.VERTICAL);

        int espacio = (int) (16 * contexto.getResources().getDisplayMetrics().density);

        contenido.setPadding(espacio, espacio, espacio, espacio);

        scroll.addView(contenido);

        txtFila = new TextView(contexto);
        txtFila.setTextSize(18);
        contenido.addView(txtFila);

        txtCombinacion = new TextView(contexto);
        contenido.addView(txtCombinacion);

        txtProgreso = new TextView(contexto);
        contenido.addView(txtProgreso);

        for (String estado : estados) {

            TextView etiqueta = new TextView(contexto);

            etiqueta.setText("P(" + estado + ")");

            contenido.addView(etiqueta);

            EditText campo = new EditText(contexto);

            campo.setSingleLine(true);

            campo.setHint("0.0");

            campo.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL | InputType.TYPE_NUMBER_FLAG_SIGNED);

            campos.add(campo);

            contenido.addView(campo);
        }

        LinearLayout navegacion = new LinearLayout(contexto);

        navegacion.setOrientation(LinearLayout.HORIZONTAL);

        btnAnterior = new Button(contexto);
        btnAnterior.setText("Anterior");

        btnSiguiente = new Button(contexto);
        btnSiguiente.setText("Siguiente");

        navegacion.addView(btnAnterior, new LinearLayout.LayoutParams(0, -2, 1f));

        navegacion.addView(btnSiguiente, new LinearLayout.LayoutParams(0, -2, 1f));

        contenido.addView(navegacion);

        TextView aviso = new TextView(contexto);

        aviso.setText("Guarda cada fila antes de cambiar a otra.");

        contenido.addView(aviso);

        btnAnterior.setOnClickListener(v -> {

            if (filaActual > 0) {

                filaActual--;

                cargarFila();
            }
        });

        btnSiguiente.setOnClickListener(v -> {

            if (filaActual < totalFilas - 1) {

                filaActual++;

                cargarFila();
            }
        });

        AlertDialog dialogo = new AlertDialog.Builder(contexto)
                        .setTitle("CPT de " + nombreNodo)
                        .setView(scroll)
                        .setPositiveButton("Guardar fila", null)
                        .setNegativeButton("Cerrar", null)
                        .create();

        dialogo.setOnDismissListener(d -> alCerrar.run());

        dialogo.show();

        dialogo.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> guardarFila());

        cargarFila();
    }

    private List<String> obtenerCombinacion() {

        List<String> combinacion = new ArrayList<>();

        int indice = filaActual;

        for (int i = estadosPadres.size() - 1; i >= 0; i--) {

            List<String> lista = estadosPadres.get(i);

            int posicion = indice % lista.size();

            combinacion.add(0, lista.get(posicion));

            indice /= lista.size();
        }

        return combinacion;
    }

    private void cargarFila() {

        txtFila.setText("Fila " + (filaActual + 1) + " de " + totalFilas);

        List<String> combinacion = obtenerCombinacion();

        StringBuilder texto = new StringBuilder();

        if (padres.isEmpty()) {

            texto.append("Nodo sin padres");

        } else {

            for (int i = 0; i < padres.size(); i++) {

                texto.append(padres.get(i)).append(" = ").append(combinacion.get(i)).append("\n");
            }
        }

        txtCombinacion.setText(texto.toString());

        for (EditText campo : campos) {

            campo.setText("");
        }

        try {

            double[] valores = tabla.getProbabilidades(combinacion);

            for (int i = 0; i < valores.length; i++) {

                campos.get(i).setText(String.valueOf(valores[i]));
            }

        } catch (IllegalStateException error) {

            // La fila todavia no tiene probabilidades.
        }

        btnAnterior.setEnabled(filaActual > 0);

        btnSiguiente.setEnabled(filaActual < totalFilas - 1);

        actualizarProgreso();
    }

    private void guardarFila() {

        try {

            double[] valores = new double[estados.size()];

            for (int i = 0; i < campos.size(); i++) {

                String texto = campos.get(i).getText().toString().trim();

                if (texto.isEmpty()) {

                    throw new IllegalArgumentException("Completa todas las probabilidades");
                }

                valores[i] = Double.parseDouble(texto.replace(',', '.'));
            }

            tabla.agregarProbabilidades(obtenerCombinacion(), valores);

            actualizarProgreso();

            String mensaje = tabla.esCompleta()
                    ? "CPT completa"
                    : "Fila guardada correctamente";

            Toast.makeText(contexto, mensaje, Toast.LENGTH_SHORT).show();

        } catch (NumberFormatException error) {

            Toast.makeText(contexto, "Introduce numeros validos", Toast.LENGTH_LONG).show();

        } catch (IllegalArgumentException | IllegalStateException error) {

            Toast.makeText(contexto, error.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void actualizarProgreso() {

        txtProgreso.setText("Filas guardadas: " + tabla.cantidadFilasRegistradas() + " / " + totalFilas);
    }
}
