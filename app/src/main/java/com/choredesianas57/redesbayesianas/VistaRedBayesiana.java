package com.choredesianas57.redesbayesianas;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.PointF;
import android.util.AttributeSet;
import android.view.View;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class VistaRedBayesiana extends View {

    private RedBayesiana red;

    private final Paint pincel = new Paint(Paint.ANTI_ALIAS_FLAG);

    public VistaRedBayesiana(Context context, AttributeSet attrs) {

        super(context, attrs);
    }

    public void setRed(RedBayesiana red) {

        this.red = red;

        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {

        super.onDraw(canvas);

        float densidad = getResources().getDisplayMetrics().density;

        float centroX = getWidth() / 2f;
        float centroY = getHeight() / 2f;

        pincel.setStyle(Paint.Style.FILL);
        pincel.setTextAlign(Paint.Align.CENTER);

        if (red == null || red.cantidadNodos() == 0) {

            pincel.setColor(Color.DKGRAY);
            pincel.setTextSize(14 * densidad);

            canvas.drawText("Red vacia", centroX, centroY, pincel);

            return;
        }

        List<NodoBayesiano> nodos = red.getNodos();

        int cantidad = nodos.size();

        float espacio = Math.min(getWidth(), getHeight());

        float radioOrbita = espacio * 0.34f;

        float radioNodo = Math.min(32 * densidad, espacio * 0.09f);

        if (cantidad > 1) {

            float separacion = (float) (2 * radioOrbita * Math.sin(Math.PI / cantidad));

            radioNodo = Math.min(radioNodo, separacion * 0.38f);
        }

        Map<String, PointF> posiciones = new LinkedHashMap<>();

        // CALCULAR POSICIONES

        for (int i = 0; i < cantidad; i++) {

            double angulo = 2 * Math.PI * i / cantidad - Math.PI / 2;

            float x = centroX;
            float y = centroY;

            if (cantidad > 1) {

                x += radioOrbita * Math.cos(angulo);
                y += radioOrbita * Math.sin(angulo);
            }

            posiciones.put(nodos.get(i).getNombre(), new PointF(x, y));
        }

        // DIBUJAR ARCOS

        for (NodoBayesiano nodo : nodos) {

            String hijo = nodo.getNombre();

            for (String padre : red.getPadres(hijo)) {

                dibujarFlecha(canvas, posiciones.get(padre), posiciones.get(hijo), radioNodo, densidad);
            }
        }

        // DIBUJAR NODOS

        for (NodoBayesiano nodo : nodos) {

            PointF punto = posiciones.get(nodo.getNombre());

            pincel.setStyle(Paint.Style.FILL);
            pincel.setColor(Color.rgb(219, 234, 254));

            canvas.drawCircle(punto.x, punto.y, radioNodo, pincel);

            pincel.setStyle(Paint.Style.STROKE);
            pincel.setStrokeWidth(2 * densidad);
            pincel.setColor(Color.rgb(37, 99, 235));

            canvas.drawCircle(punto.x, punto.y, radioNodo, pincel);

            pincel.setStyle(Paint.Style.FILL);
            pincel.setColor(Color.rgb(30, 58, 138));

            pincel.setTextSize(11 * densidad);

            String nombre = nodo.getNombre();

            // Ajustar nombres largos al circulo

            float anchoDisponible = radioNodo * 1.8f;

            float anchoTexto = pincel.measureText(nombre);

            if (anchoTexto > anchoDisponible) {

                float proporcion = anchoDisponible / anchoTexto;

                pincel.setTextSize(pincel.getTextSize() * proporcion);
            }

            canvas.drawText(nombre, punto.x, punto.y - (pincel.ascent() + pincel.descent()) / 2, pincel);
        }
    }

    private void dibujarFlecha(Canvas canvas, PointF origen, PointF destino, float radio, float densidad) {

        if (origen == null || destino == null) {
            return;
        }

        float dx = destino.x - origen.x;
        float dy = destino.y - origen.y;

        double distancia = Math.hypot(dx, dy);

        if (distancia <= 2 * radio) {
            return;
        }

        float ux = (float) (dx / distancia);
        float uy = (float) (dy / distancia);

        float inicioX = origen.x + ux * radio;
        float inicioY = origen.y + uy * radio;

        float finX = destino.x - ux * radio;
        float finY = destino.y - uy * radio;

        pincel.setColor(Color.DKGRAY);
        pincel.setStrokeWidth(2 * densidad);
        pincel.setStyle(Paint.Style.STROKE);

        canvas.drawLine(inicioX, inicioY, finX, finY, pincel);

        double angulo = Math.atan2(dy, dx);

        float longitud = 10 * densidad;

        float x1 = finX - longitud * (float) Math.cos(angulo - Math.PI / 6);

        float y1 = finY - longitud * (float) Math.sin(angulo - Math.PI / 6);

        float x2 = finX - longitud * (float) Math.cos(angulo + Math.PI / 6);

        float y2 = finY - longitud * (float) Math.sin(angulo + Math.PI / 6);

        canvas.drawLine(finX, finY, x1, y1, pincel);

        canvas.drawLine(finX, finY, x2, y2, pincel);
    }
}
