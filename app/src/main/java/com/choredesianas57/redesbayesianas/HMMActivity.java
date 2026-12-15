package com.choredesianas57.redesbayesianas;

import android.app.Activity;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import java.util.Locale;

public class HMMActivity extends Activity {
    private EditText edtEstados;
    private EditText edtObservaciones;
    private EditText edtTransicion;
    private EditText edtEmision;
    private EditText edtInicial;
    private EditText edtSecuencia;
    private TextView txtResultado;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_hmm);
        edtEstados = findViewById(R.id.edtEstadosHMM);
        edtObservaciones = findViewById(R.id.edtObservacionesHMM);
        edtTransicion = findViewById(R.id.edtTransicion);
        edtEmision = findViewById(R.id.edtEmision);
        edtInicial = findViewById(R.id.edtInicial);
        edtSecuencia = findViewById(R.id.edtSecuencia);
        txtResultado = findViewById(R.id.txtResultadoHMM);
        findViewById(R.id.btnCalcularHMM).setOnClickListener(v -> calcular());
        findViewById(R.id.btnEjemploHMM).setOnClickListener(v -> cargarEjemplo());
        findViewById(R.id.btnLimpiarHMM).setOnClickListener(v -> limpiar());
    }

    private String[] leerLista(String texto) {
        String[] elementos = texto.trim().split(",", -1);
        for (int i = 0; i < elementos.length; i++) {
            elementos[i] = elementos[i].trim();
            if (elementos[i].isEmpty()) {
                throw new IllegalArgumentException("No se permiten campos vacios");
            }
        }
        return elementos;
    }

    private double[] leerVector(String texto) {
        String[] elementos = leerLista(texto);
        double[] valores = new double[elementos.length];
        for (int i = 0; i < elementos.length; i++) {
            valores[i] = Double.parseDouble(elementos[i]);
        }
        return valores;
    }

    private double[][] leerMatriz(String texto) {
        String[] filas = texto.trim().split("[;\\n]", -1);
        double[][] matriz = new double[filas.length][];
        for (int i = 0; i < filas.length; i++) {
            matriz[i] = leerVector(filas[i]);
        }
        return matriz;
    }

    private void calcular() {
        try {
            String[] estados = leerLista(edtEstados.getText().toString());
            String[] observaciones = leerLista(edtObservaciones.getText().toString());
            double[][] A = leerMatriz(edtTransicion.getText().toString());
            double[][] B = leerMatriz(edtEmision.getText().toString());
            double[] inicial = leerVector(edtInicial.getText().toString());
            String[] secuencia = leerLista(edtSecuencia.getText().toString());
            ModeloHMM modelo = new ModeloHMM(estados, observaciones, A, B, inicial);
            MotorHMM motor = new MotorHMM(modelo);
            double[][] alfa = motor.calcularForward(secuencia);
            double[][] beta = motor.calcularBackward(secuencia);
            double forward = motor.probabilidadForward(secuencia);
            double backward = motor.probabilidadBackward(secuencia);
            StringBuilder resultado = new StringBuilder();
            EditText campoPaso = findViewById(R.id.edtPasoHMM);
            String textoPaso = campoPaso.getText().toString().trim();
            int inicio = 0;
            int fin = secuencia.length;
            if (!textoPaso.isEmpty()) {
                int paso = Integer.parseInt(textoPaso);
                if (paso < 1 || paso > secuencia.length) {
                    throw new IllegalArgumentException("El tiempo debe estar entre 1 y " + secuencia.length);
                }
                inicio = paso - 1;
                fin = paso;
            }
            for (int t = inicio; t < fin; t++) {
                agregarPaso(resultado, alfa, beta, estados, secuencia, t);
            }
            resultado.append("\nPROBABILIDAD FINAL\n\n");
            resultado.append("Forward: ").append(formato(forward)).append("\n");
            resultado.append("Backward: ").append(formato(backward)).append("\n");
            if (forward == 0.0 && backward == 0.0) {
                resultado.append("\nProbabilidad cero o perdida de precision numerica.");
            } else if (Math.abs(forward - backward) <= 1e-9 * Math.max(forward, backward)) {
                resultado.append("\nAmbos resultados coinciden");
            } else {
                resultado.append("\nLos resultados no coinciden");
            }
            txtResultado.setText(resultado.toString());
        } catch (NumberFormatException error) {
            mostrarError("Introduce probabilidades numericas validas");
        } catch (IllegalArgumentException | IllegalStateException error) {
            mostrarError(error.getMessage());
        }
    }

    private void agregarMatriz(StringBuilder texto, double[][] matriz, String[] estados, String[] secuencia) {
        for (int t = 0; t < matriz.length; t++) {
            texto.append("t = ").append(t + 1).append(" (").append(secuencia[t]).append(")\n");
            for (int i = 0; i < estados.length; i++) {
                texto.append(estados[i]).append(": ").append(formato(matriz[t][i])).append("\n");
            }
            texto.append("\n");
        }
    }

    private String formato(double valor) {
        return String.format(Locale.US, "%.9g", valor);
    }

    private void mostrarError(String mensaje) {
        txtResultado.setText("Error: " + mensaje);
        Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show();
    }

    private void cargarEjemplo() {
        edtEstados.setText("E1, E2");
        edtObservaciones.setText("O1, O2, O3");
        edtTransicion.setText("0.7, 0.3\n0.4, 0.6");
        edtEmision.setText("0.1, 0.4, 0.5\n0.6, 0.3, 0.1");
        edtInicial.setText("0.6, 0.4");
        edtSecuencia.setText("O1, O2, O3");
        txtResultado.setText("Sin resultados");
        ((EditText) findViewById(R.id.edtPasoHMM)).setText("");
    }

    private void limpiar() {
        edtEstados.setText("");
        edtObservaciones.setText("");
        edtTransicion.setText("");
        edtEmision.setText("");
        edtInicial.setText("");
        edtSecuencia.setText("");
        txtResultado.setText("Sin resultados");
        ((EditText) findViewById(R.id.edtPasoHMM)).setText("");
    }
    private void agregarPaso(StringBuilder texto, double[][] alfa, double[][] beta, String[] estados, String[] secuencia, int t) {
        texto.append("\nTIEMPO ").append(t + 1);
        texto.append("\nObservacion: ").append(secuencia[t]).append("\n\n");
        double sumaAlfa = 0.0;
        double sumaProducto = 0.0;
        for (int i = 0; i < estados.length; i++) {
            sumaAlfa += alfa[t][i];
            sumaProducto += alfa[t][i] * beta[t][i];
        }
        for (int i = 0; i < estados.length; i++) {
            texto.append(estados[i]).append("\n");
            texto.append("Alfa: ").append(formato(alfa[t][i])).append("\n");
            texto.append("Beta: ").append(formato(beta[t][i])).append("\n");
            if (sumaProducto > 0) {
                double gamma = alfa[t][i] * beta[t][i] / sumaProducto;
                texto.append("Gamma: ").append(formato(gamma)).append("\n");
            } else {
                texto.append("Gamma: No definida\n");
            }
            texto.append("\n");
        }
        texto.append("Probabilidad acumulada hasta t: ").append(formato(sumaAlfa)).append("\n");
        texto.append("Probabilidad de la secuencia completa: ").append(formato(sumaProducto)).append("\n");
    }
}