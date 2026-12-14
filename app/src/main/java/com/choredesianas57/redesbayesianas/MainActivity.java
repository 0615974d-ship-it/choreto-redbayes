package com.choredesianas57.redesbayesianas;

import android.app.Activity;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import java.util.ArrayList;
import java.util.List;
import android.widget.LinearLayout;
import android.widget.AdapterView;
import android.view.View;
import java.util.Map;
import java.util.LinkedHashMap;
import android.widget.CheckBox;
import android.content.Intent;
import android.app.AlertDialog;
import android.net.Uri;
import org.json.JSONException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.InputStreamReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import android.print.PrintManager;
import android.print.PrintAttributes;
import android.webkit.WebView;
import android.webkit.WebViewClient;

public class MainActivity extends Activity {
    private RedBayesiana red = new RedBayesiana();
    private static final int SOLICITUD_EXPORTAR = 1001;
    private static final int SOLICITUD_IMPORTAR = 1002;
    private String jsonPendiente;
    private EditText edtNombreNodo;
    private EditText edtEstadosNodo;
    private TextView txtCantidadNodos;
    private TextView txtListaNodos;
    private Spinner spnPadre;
    private Spinner spnHijo;
    private TextView txtListaArcos;
    private VistaRedBayesiana vistaRed;
    private Spinner spnNodoCpt;
    private TextView txtEstadoCpt;
    private LinearLayout contenedorConsultas;
    private final Map<String, CheckBox> selectoresConsulta = new LinkedHashMap<>();
    private LinearLayout contenedorEvidencias;
    private TextView txtResultadoConsulta;
    private final Map<String, Spinner> selectoresEvidencia = new LinkedHashMap<>();
    private WebView webReporte;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        edtNombreNodo = findViewById(R.id.edtNombreNodo);
        edtEstadosNodo = findViewById(R.id.edtEstadosNodo);
        txtCantidadNodos = findViewById(R.id.txtCantidadNodos);
        txtListaNodos = findViewById(R.id.txtListaNodos);
        Button btnAgregarNodo = findViewById(R.id.btnAgregarNodo);
        btnAgregarNodo.setOnClickListener(vista -> agregarNodo());
        spnPadre = findViewById(R.id.spnPadre);
        spnHijo = findViewById(R.id.spnHijo);
        txtListaArcos = findViewById(R.id.txtListaArcos);
        vistaRed = findViewById(R.id.vistaRed);
        Button btnAgregarArco = findViewById(R.id.btnAgregarArco);
        Button btnEditarArco = findViewById(R.id.btnEditarArco);
        btnEditarArco.setOnClickListener(vista -> editarArco());
        btnAgregarArco.setOnClickListener(vista -> agregarArco());
        spnNodoCpt = findViewById(R.id.spnNodoCpt);
        txtEstadoCpt = findViewById(R.id.txtEstadoCpt);
        Button btnConfigurarCpt = findViewById(R.id.btnConfigurarCpt);
        Button btnEditarNodo = findViewById(R.id.btnEditarNodo);
        btnEditarNodo.setOnClickListener(vista -> editarNodo());
        btnConfigurarCpt.setOnClickListener(vista -> configurarCpt());
        contenedorConsultas = findViewById(R.id.contenedorConsultas);
        contenedorEvidencias = findViewById(R.id.contenedorEvidencias);
        txtResultadoConsulta = findViewById(R.id.txtResultadoConsulta);
        Button btnConsultar = findViewById(R.id.btnConsultar);
        btnConsultar.setOnClickListener(vista -> realizarConsulta());
        Button btnExportar = findViewById(R.id.btnExportar);
        Button btnImportar = findViewById(R.id.btnImportar);
        btnExportar.setOnClickListener(vista -> exportarRed());
        btnImportar.setOnClickListener(vista -> importarRed());
        Button btnReporte = findViewById(R.id.btnReporte);
        btnReporte.setOnClickListener(vista -> generarReporte());
        Button btnNuevaRed = findViewById(R.id.btnNuevaRed);
        btnNuevaRed.setOnClickListener(vista -> nuevaRed());
        actualizarPantalla();
    }

    private void agregarNodo() {
        try {
            String nombre = edtNombreNodo.getText().toString().trim();
            String textoEstados = edtEstadosNodo.getText().toString().trim();
            if (nombre.isEmpty()) {
                throw new IllegalArgumentException("Escribe el nombre del nodo");
            }
            if (textoEstados.isEmpty()) {
                throw new IllegalArgumentException("Escribe los estados del nodo");
            }
            NodoBayesiano nodo = new NodoBayesiano(nombre);
            String[] estados = textoEstados.split(",", -1);
            if (estados.length < 2) {
                throw new IllegalArgumentException("Introduce al menos dos estados");
            }
            for (String estado : estados) {
                String limpio = estado.trim();
                if (limpio.isEmpty()) {
                    throw new IllegalArgumentException("No puede haber estados vacios");
                }
                if (nodo.getEstados().contains(limpio)) {
                    throw new IllegalArgumentException("Estado duplicado: " + limpio);
                }
                nodo.agregarEstado(limpio);
            }
            red.agregarNodo(nodo);
            edtNombreNodo.setText("");
            edtEstadosNodo.setText("");
            actualizarPantalla();
            Toast.makeText(this, "Nodo agregado correctamente", Toast.LENGTH_SHORT).show();
        } catch (IllegalArgumentException | IllegalStateException error) {
            Toast.makeText(this, error.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void actualizarPantalla() {
        txtCantidadNodos.setText("Nodos registrados: " + red.cantidadNodos() + " / 10");
        StringBuilder contenido = new StringBuilder();
        for (NodoBayesiano nodo : red.getNodos()) {
            contenido.append(nodo.getNombre()).append(" : ").append(nodo.getEstados()).append("\n");
        }
        if (contenido.length() == 0) {
            txtListaNodos.setText("No hay nodos registrados.");
        } else {
            txtListaNodos.setText(contenido.toString());
        }
        actualizarSelectores();
        actualizarArcos();
        vistaRed.setRed(red);
        actualizarEstadoCpt();
        actualizarConsultas();
        actualizarEvidencias();
        limpiarResultadoConsulta();
    }

    private void agregarArco() {
        try {
            if (red.cantidadNodos() < 2) {
                throw new IllegalArgumentException("Registra al menos dos nodos");
            }
            Object padreSeleccionado = spnPadre.getSelectedItem();
            Object hijoSeleccionado = spnHijo.getSelectedItem();
            if (padreSeleccionado == null || hijoSeleccionado == null) {
                throw new IllegalArgumentException("Selecciona ambos nodos");
            }
            String padre = padreSeleccionado.toString();
            String hijo = hijoSeleccionado.toString();
            red.agregarArco(padre, hijo);
            actualizarPantalla();
            Toast.makeText(this,"Arco agregado correctamente", Toast.LENGTH_SHORT).show();
        } catch (IllegalArgumentException | IllegalStateException error) {
            Toast.makeText(this, error.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void actualizarSelectores() {
        List<String> nombres = new ArrayList<>();
        for (NodoBayesiano nodo : red.getNodos()) {
            nombres.add(nodo.getNombre());
        }
        Object padreAnterior = spnPadre.getSelectedItem();
        Object hijoAnterior = spnHijo.getSelectedItem();
        ArrayAdapter<String> adaptador = new ArrayAdapter<>(this,android.R.layout.simple_spinner_item, nombres);
        adaptador.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spnPadre.setAdapter(adaptador);
        spnHijo.setAdapter(adaptador);
        Object cptAnterior = spnNodoCpt.getSelectedItem();
        spnNodoCpt.setAdapter(adaptador);
        int indiceCpt = nombres.indexOf(cptAnterior);
        if (indiceCpt >= 0) {
            spnNodoCpt.setSelection(indiceCpt);
        }
        int indicePadre = nombres.indexOf(padreAnterior);
        int indiceHijo = nombres.indexOf(hijoAnterior);
        if (indicePadre >= 0) {
            spnPadre.setSelection(indicePadre);
        }
        if (indiceHijo >= 0) {
            spnHijo.setSelection(indiceHijo);
        } else if (nombres.size() > 1) {
            spnHijo.setSelection(1);
        }
    }

    private void actualizarArcos() {
        StringBuilder contenido = new StringBuilder();
        for (NodoBayesiano nodo : red.getNodos()) {
            String hijo = nodo.getNombre();
            for (String padre : red.getPadres(hijo)) {
                contenido.append(padre).append(" → ").append(hijo).append("\n");
            }
        }
        if (contenido.length() == 0) {
            txtListaArcos.setText("No hay arcos registrados.");
        } else {
            txtListaArcos.setText(contenido.toString());
        }
    }

    private void configurarCpt() {
        try {
            Object seleccionado = spnNodoCpt.getSelectedItem();
            if (seleccionado == null) {
                throw new IllegalArgumentException("Selecciona un nodo");
            }
            String nombre = seleccionado.toString();
            EditorCPT editor = new EditorCPT(this, red, nombre, () -> {
                actualizarEstadoCpt();
                limpiarResultadoConsulta();
            });
            editor.mostrar();
        } catch (IllegalArgumentException | IllegalStateException error) {
            Toast.makeText(this, error.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void actualizarEstadoCpt() {
        int completas = 0;
        for (NodoBayesiano nodo : red.getNodos()) {
            try {
                TablaCPT tabla = red.getCPT(nodo.getNombre());
                if (tabla.esCompleta()) {
                    completas++;
                }
            } catch (IllegalStateException error) {
                // CPT inexistente o incompatible.
            }
        }
        txtEstadoCpt.setText("CPT completas: " + completas + " / " + red.cantidadNodos());
    }
    private void actualizarConsultas() {
        Map<String, Boolean> anteriores = new LinkedHashMap<>();
        for (Map.Entry<String, CheckBox> entrada : selectoresConsulta.entrySet()) {
            anteriores.put(entrada.getKey(), entrada.getValue().isChecked());
        }
        contenedorConsultas.removeAllViews();
        selectoresConsulta.clear();
        for (NodoBayesiano nodo : red.getNodos()) {
            String nombre = nodo.getNombre();
            CheckBox casilla = new CheckBox(this);
            casilla.setText(nombre);
            casilla.setChecked(Boolean.TRUE.equals(anteriores.get(nombre)));
            selectoresConsulta.put(nombre, casilla);
            contenedorConsultas.addView(casilla);
        }
        for (CheckBox selector : selectoresConsulta.values()) {
            selector.setOnCheckedChangeListener((boton, seleccionado) -> {
                actualizarEvidencias();
                limpiarResultadoConsulta();
            });
        }
    }

    private void actualizarEvidencias() {
        Map<String, Integer> anteriores = new LinkedHashMap<>();
        for (Map.Entry<String, Spinner> entrada : selectoresEvidencia.entrySet()) {
            anteriores.put(entrada.getKey(), entrada.getValue().getSelectedItemPosition());
        }
        contenedorEvidencias.removeAllViews();
        selectoresEvidencia.clear();
        for (NodoBayesiano nodo : red.getNodos()) {
            String nombre = nodo.getNombre();
            CheckBox consulta = selectoresConsulta.get(nombre);
            if (consulta != null && consulta.isChecked()) {
                continue;
            }
            TextView etiqueta = new TextView(this);
            etiqueta.setText(nombre);
            contenedorEvidencias.addView(etiqueta);
            List<String> opciones = new ArrayList<>();
            opciones.add("Sin evidencia");
            opciones.addAll(nodo.getEstados());
            Spinner selector = new Spinner(this);
            ArrayAdapter<String> adaptador = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, opciones);
            adaptador.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            selector.setAdapter(adaptador);
            Integer posicion = anteriores.get(nombre);
            if (posicion != null && posicion >= 0 && posicion < opciones.size()) {
                selector.setSelection(posicion);
            }
            contenedorEvidencias.addView(selector);
            selectoresEvidencia.put(nombre, selector);
            final int[] ultimaPosicion = {selector.getSelectedItemPosition()};
            selector.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                        @Override
                        public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                            if (selectoresEvidencia.get(nombre) == selector && position != ultimaPosicion[0]) {
                                ultimaPosicion[0] = position;
                                limpiarResultadoConsulta();
                            }
                        }
                        @Override
                        public void onNothingSelected(AdapterView<?> parent) {
                        }
                    });
        }
    }

    private boolean realizarConsulta() {
        try {
            List<String> consultas = new ArrayList<>();
            Map<String, String> evidencia = new LinkedHashMap<>();
            for (Map.Entry<String, CheckBox> entrada : selectoresConsulta.entrySet()) {
                if (entrada.getValue().isChecked()) {
                    consultas.add(entrada.getKey());
                }
            }
            if (consultas.isEmpty()) {
                throw new IllegalArgumentException("Selecciona al menos una variable de consulta");
            }
            for (Map.Entry<String, Spinner> entrada : selectoresEvidencia.entrySet()) {
                Spinner selector = entrada.getValue();
                if (selector.getSelectedItemPosition() > 0) {
                    evidencia.put(entrada.getKey(), selector.getSelectedItem().toString());
                }
            }
            MotorInferencia motor = new MotorInferencia(red);
            Factor resultado = motor.consultarConjunta(consultas, evidencia);
            mostrarResultado(resultado, evidencia);
            return true;
        } catch (IllegalArgumentException | IllegalStateException error) {
            txtResultadoConsulta.setText("Error: " + error.getMessage());
            Toast.makeText(this, error.getMessage(), Toast.LENGTH_LONG).show();
            return false;
        }
    }

    private void mostrarResultado(Factor resultado, Map<String, String> evidencia) {
        List<String> variables = resultado.getVariables();
        StringBuilder texto = new StringBuilder();
        texto.append("Resultado de la consulta\n\n");
        texto.append("Variables: ").append(variables).append("\n");
        texto.append("Evidencias: ").append(evidencia.isEmpty() ? "Ninguna" : evidencia.toString()).append("\n\n");
        double suma = 0.0;
        for (int i = 0; i < resultado.cantidadCombinaciones(); i++) {
            List<String> combinacion = new ArrayList<>();
            int indice = i;
            for (int j = variables.size() - 1; j >= 0; j--) {
                List<String> estados = resultado.getEstados(variables.get(j));
                int posicion = indice % estados.size();
                combinacion.add(0, estados.get(posicion));
                indice /= estados.size();
            }
            double probabilidad = resultado.getValor(combinacion);
            suma += probabilidad;
            texto.append("P(");
            for (int j = 0; j < variables.size(); j++) {
                if (j > 0) {
                    texto.append(", ");
                }
                texto.append(variables.get(j)).append("=").append(combinacion.get(j));
            }
            texto.append(") = ");
            texto.append(String.format(java.util.Locale.US, "%.6f", probabilidad));
            texto.append("\n\n");
        }
        texto.append("Suma de probabilidades: ");
        texto.append(String.format(java.util.Locale.US, "%.6f", suma));
        txtResultadoConsulta.setText(texto.toString());
    }

    private void exportarRed() {
        try {
            jsonPendiente = GestorJSON.exportar(red);
            Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("application/json");
            intent.putExtra(Intent.EXTRA_TITLE, "red_bayesiana.json");
            startActivityForResult(intent, SOLICITUD_EXPORTAR);
        } catch (JSONException | IllegalArgumentException | IllegalStateException error) {
            Toast.makeText(this, error.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void importarRed() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("*/*");
        startActivityForResult(intent, SOLICITUD_IMPORTAR);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != SOLICITUD_EXPORTAR && requestCode != SOLICITUD_IMPORTAR) {
            return;
        }
        if (resultCode != RESULT_OK || data == null || data.getData() == null) {
            if (requestCode == SOLICITUD_EXPORTAR) {
                jsonPendiente = null;
            }
            return;
        }
        Uri uri = data.getData();
        try {
            if (requestCode == SOLICITUD_EXPORTAR) {
                guardarArchivo(uri);
            } else if (requestCode == SOLICITUD_IMPORTAR) {
                abrirArchivo(uri);
            }
        } catch (JSONException error) {
            Toast.makeText(this, "Archivo JSON invalido o dañado", Toast.LENGTH_LONG).show();
        } catch (IOException | IllegalArgumentException | IllegalStateException | SecurityException error) {
            Toast.makeText(this, "Error: " + error.getMessage(), Toast.LENGTH_LONG).show();
        } finally {
            if (requestCode == SOLICITUD_EXPORTAR) {
                jsonPendiente = null;
            }
        }
    }

    private void guardarArchivo(Uri uri) throws IOException {
        if (jsonPendiente == null) {
            throw new IllegalStateException("No hay una red para guardar");
        }
        try (OutputStream salida = getContentResolver().openOutputStream(uri, "wt")) {
            if (salida == null) {
                throw new IOException("No se pudo abrir el archivo");
            }
            salida.write(jsonPendiente.getBytes(StandardCharsets.UTF_8));
        }
        Toast.makeText(this, "Red guardada correctamente", Toast.LENGTH_LONG).show();
    }

    private void abrirArchivo(Uri uri) throws IOException, JSONException {
        StringBuilder contenido = new StringBuilder();
        try (InputStream entrada = getContentResolver().openInputStream(uri)) {
            if (entrada == null) {
                throw new IOException("No se pudo leer el archivo");
            }
            try (InputStreamReader lector = new InputStreamReader(entrada, StandardCharsets.UTF_8)) {
                char[] buffer = new char[4096];
                int cantidad;
                while ((cantidad = lector.read(buffer)) != -1) {
                    contenido.append(buffer, 0, cantidad);
                }
            }
        }
        RedBayesiana nuevaRed = GestorJSON.importar(contenido.toString());
        if (red.cantidadNodos() > 0) {
            new AlertDialog.Builder(this).setTitle("Importar red").setMessage("La red actual sera reemplazada. ¿Continuar?")
                    .setPositiveButton("Aceptar", (dialogo, opcion) -> aplicarRedImportada(nuevaRed))
                    .setNegativeButton("Cancelar", null).show();
        } else {

            aplicarRedImportada(nuevaRed);
        }
    }

    private void aplicarRedImportada(RedBayesiana nuevaRed) {
        red = nuevaRed;
        selectoresConsulta.clear();
        selectoresEvidencia.clear();
        actualizarPantalla();
        txtResultadoConsulta.setText("No hay consultas realizadas.");
        Toast.makeText(this, "Red importada correctamente", Toast.LENGTH_LONG).show();
    }

    private void editarNodo() {
        Object seleccionado = spnNodoCpt.getSelectedItem();
        if (seleccionado == null) {
            Toast.makeText(this, "Selecciona un nodo", Toast.LENGTH_SHORT).show();
            return;
        }
        String nombreAnterior = seleccionado.toString();
        NodoBayesiano nodo = red.getNodo(nombreAnterior);
        LinearLayout contenido = new LinearLayout(this);
        contenido.setOrientation(LinearLayout.VERTICAL);
        contenido.setPadding(32, 16, 32, 16);
        TextView etiquetaNombre = new TextView(this);
        etiquetaNombre.setText("Nombre del nodo");
        contenido.addView(etiquetaNombre);
        EditText campoNombre = new EditText(this);
        campoNombre.setSingleLine(true);
        campoNombre.setText(nodo.getNombre());
        contenido.addView(campoNombre);
        TextView etiquetaEstados = new TextView(this);
        etiquetaEstados.setText("Estados separados por comas");
        contenido.addView(etiquetaEstados);
        EditText campoEstados = new EditText(this);
        String textoOriginal = String.join(", ", nodo.getEstados());
        campoEstados.setText(textoOriginal);
        contenido.addView(campoEstados);
        TextView aviso = new TextView(this);
        aviso.setText("Si modificas los estados, deberas configurar " + "nuevamente las CPT afectadas.");
        contenido.addView(aviso);
        AlertDialog dialogo = new AlertDialog.Builder(this).setTitle("Editar nodo").setView(contenido).setPositiveButton("Guardar", null)
                .setNegativeButton("Cancelar", null).create();
        dialogo.show();
        dialogo.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(vista -> {
            try {
                String nombreNuevo = campoNombre.getText().toString().trim();
                String textoEstados = campoEstados.getText().toString();
                List<String> estados = new ArrayList<>();
                if (textoEstados.equals(textoOriginal)) {
                    estados.addAll(nodo.getEstados());
                } else {
                    for (String estado : textoEstados.split(",", -1)) {
                        estados.add(estado.trim());
                    }
                }
                RedBayesiana nuevaRed = red.editarNodo(nombreAnterior, nombreNuevo, estados);
                red = nuevaRed;
                selectoresConsulta.clear();
                selectoresEvidencia.clear();
                actualizarPantalla();
                txtResultadoConsulta.setText("No hay consultas realizadas.");
                dialogo.dismiss();
                Toast.makeText(this, "Nodo modificado correctamente", Toast.LENGTH_SHORT).show();
            } catch (IllegalArgumentException | IllegalStateException error) {
                Toast.makeText(this, error.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void editarArco() {
        Object padre = spnPadre.getSelectedItem();
        Object hijo = spnHijo.getSelectedItem();
        if (padre == null || hijo == null) {
            Toast.makeText(this, "Selecciona ambos nodos", Toast.LENGTH_SHORT).show();
            return;
        }
        String padreAnterior = padre.toString();
        String hijoAnterior = hijo.toString();
        if (!red.getPadres(hijoAnterior).contains(padreAnterior)) {
            Toast.makeText(this, "El arco seleccionado no existe", Toast.LENGTH_LONG).show();
            return;
        }
        LinearLayout contenido = new LinearLayout(this);
        contenido.setOrientation(LinearLayout.VERTICAL);
        contenido.setPadding(32, 16, 32, 16);
        List<String> nombres = new ArrayList<>();
        for (NodoBayesiano nodo : red.getNodos()) {
            nombres.add(nodo.getNombre());
        }
        ArrayAdapter<String> adaptador = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, nombres);
        adaptador.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        TextView etiquetaPadre = new TextView(this);
        etiquetaPadre.setText("Nuevo nodo padre");
        contenido.addView(etiquetaPadre);
        Spinner nuevoPadre = new Spinner(this);
        nuevoPadre.setAdapter(adaptador);
        nuevoPadre.setSelection(nombres.indexOf(padreAnterior));
        contenido.addView(nuevoPadre);
        TextView etiquetaHijo = new TextView(this);
        etiquetaHijo.setText("Nuevo nodo hijo");
        contenido.addView(etiquetaHijo);
        Spinner nuevoHijo = new Spinner(this);
        nuevoHijo.setAdapter(adaptador);
        nuevoHijo.setSelection(nombres.indexOf(hijoAnterior));
        contenido.addView(nuevoHijo);
        TextView aviso = new TextView(this);
        aviso.setText("Las CPT afectadas deberan configurarse nuevamente.");
        contenido.addView(aviso);
        AlertDialog dialogo = new AlertDialog.Builder(this).setTitle("Editar: " + padreAnterior + " → " + hijoAnterior).setView(contenido)
                .setPositiveButton("Guardar", null).setNeutralButton("Eliminar", null).setNegativeButton("Cancelar", null).create();
        dialogo.show();
        dialogo.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(vista -> {
            try {
                red.reemplazarArco(padreAnterior, hijoAnterior, nuevoPadre.getSelectedItem().toString(), nuevoHijo.getSelectedItem().toString());
                finalizarEdicionArco(dialogo, "Arco actualizado correctamente");
            } catch (IllegalArgumentException error) {
                Toast.makeText(this, error.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
        dialogo.getButton(AlertDialog.BUTTON_NEUTRAL).setOnClickListener(vista -> {
            new AlertDialog.Builder(this).setTitle("Eliminar arco").setMessage("¿Eliminar la relacion original?")
                    .setPositiveButton("Aceptar", (d, opcion) -> {
                        try {
                            red.eliminarArco(padreAnterior, hijoAnterior);
                            finalizarEdicionArco(dialogo, "Arco eliminado correctamente");
                        } catch (IllegalArgumentException error) {
                            Toast.makeText(this, error.getMessage(), Toast.LENGTH_LONG).show();
                        }
                    })
                    .setNegativeButton("Cancelar", null).show();
        });
    }
    private void finalizarEdicionArco(AlertDialog dialogo, String mensaje) {
        actualizarPantalla();
        txtResultadoConsulta.setText("No hay consultas realizadas.");
        dialogo.dismiss();
        Toast.makeText(this, mensaje, Toast.LENGTH_SHORT).show();
    }

    private void generarReporte() {
        if (webReporte != null) {
            return;
        }
        try {
            boolean hayConsulta = false;
            for (CheckBox casilla : selectoresConsulta.values()) {
                if (casilla.isChecked()) {
                    hayConsulta = true;
                    break;
                }
            }
            String resultado = null;
            if (hayConsulta) {
                if (!realizarConsulta()) {
                    return;
                }
                resultado = txtResultadoConsulta.getText().toString();
            }
            String html = ReporteRed.generar(red, resultado);
            PrintManager administrador = (PrintManager) getSystemService(PRINT_SERVICE);
            if (administrador == null) {
                throw new IllegalStateException("Servicio de impresion no disponible");
            }
            webReporte = new WebView(this);
            webReporte.setWebViewClient(new WebViewClient() {

                        @Override
                        public void onPageFinished(WebView vista, String url) {
                            if (webReporte != vista) {
                                return;
                            }
                            String nombre = "Reporte_choredesianas57";
                            try {
                                administrador.print(nombre, vista.createPrintDocumentAdapter(nombre),
                                        new PrintAttributes.Builder().setMediaSize(PrintAttributes.MediaSize.ISO_A4).build());
                            } catch (RuntimeException error) {
                                Toast.makeText(MainActivity.this, "No se pudo iniciar la impresion", Toast.LENGTH_LONG).show();
                            } finally {
                                webReporte = null;
                            }
                        }
                    });
            webReporte.loadDataWithBaseURL(null, html, "text/html", "UTF-8", null);
        } catch (IllegalArgumentException | IllegalStateException error) {
            Toast.makeText(this, error.getMessage(), Toast.LENGTH_LONG).show();
        }
    }
    private void limpiarResultadoConsulta() {
        txtResultadoConsulta.setText("No hay consultas realizadas.");
    }

    private void nuevaRed() {
        new AlertDialog.Builder(this).setTitle("Crear nueva red").setMessage("Se eliminara la red actual. " + "Los cambios no guardados se perderan. "
                        + "¿Deseas continuar?").setPositiveButton("Aceptar", (dialogo, opcion) -> {
                            red = new RedBayesiana();
                            edtNombreNodo.setText("");
                            edtEstadosNodo.setText("");
                            selectoresConsulta.clear();
                            selectoresEvidencia.clear();
                            actualizarPantalla();
                            limpiarResultadoConsulta();
                            Toast.makeText(this, "Nueva red creada", Toast.LENGTH_SHORT).show();
                        }).setNegativeButton("Cancelar", null).show();
    }
}