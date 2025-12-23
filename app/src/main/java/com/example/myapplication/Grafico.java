package com.example.myapplication;

import android.graphics.Canvas;
import android.graphics.drawable.Drawable;
import android.view.View;

public class Grafico {

    private Drawable drawable;   // Imagen del objeto
    private View view;           // Vista donde se dibuja

    // Posición y tamaño
    private int cenX, cenY;
    private int ancho, alto;

    // Movimiento
    private double incX, incY;   // Velocidades
    private int angulo, rotacion; // Grados

    // Área de colisión
    private static final double RADIO_INCOLISION = 0.8;

    public Grafico(View view, Drawable drawable) {
        this.view = view;
        this.drawable = drawable;
        this.ancho = drawable.getIntrinsicWidth();
        this.alto = drawable.getIntrinsicHeight();
        this.cenX = ancho / 2;
        this.cenY = alto / 2;
        this.incX = this.incY = 0;
        this.angulo = 0;
        this.rotacion = 0;
    }

    /** Dibuja el gráfico en el lienzo */
    public void dibujaGrafico(Canvas canvas) {
        int x = cenX - ancho / 2;
        int y = cenY - alto / 2;
        drawable.setBounds(x, y, x + ancho, y + alto);
        canvas.save();
        canvas.rotate((float) angulo, cenX, cenY);
        drawable.draw(canvas);
        canvas.restore();
    }

    /** Actualiza posición según velocidad y periodo */
    public void incrementaPos(double factor) {
        cenX += incX * factor;
        cenY += incY * factor;
        angulo += rotacion * factor;

        // Rebote en los bordes de la pantalla
        int anchoView = view.getWidth();
        int altoView = view.getHeight();

        if (cenX < 0) cenX = anchoView;
        if (cenX > anchoView) cenX = 0;
        if (cenY < 0) cenY = altoView;
        if (cenY > altoView) cenY = 0;
    }

    /** Comprueba colisión circular con otro gráfico */
    public boolean verificaColision(Grafico g) {
        double distancia = Math.hypot(cenX - g.cenX, cenY - g.cenY);
        return distancia < (this.getRadioColision() + g.getRadioColision());
    }

    private double getRadioColision() {
        return (ancho + alto) / 4 * RADIO_INCOLISION;
    }

    /** Distancia a otro gráfico */
    public double distancia(Grafico g) {
        return Math.hypot(cenX - g.cenX, cenY - g.cenY);
    }

    // Getters y Setters
    public int getCenX() { return cenX; }
    public void setCenX(int cenX) { this.cenX = cenX; }

    public int getCenY() { return cenY; }
    public void setCenY(int cenY) { this.cenY = cenY; }

    public int getAncho() { return ancho; }
    public int getAlto() { return alto; }

    public double getIncX() { return incX; }
    public void setIncX(double incX) { this.incX = incX; }

    public double getIncY() { return incY; }
    public void setIncY(double incY) { this.incY = incY; }

    public int getAngulo() { return angulo; }
    public void setAngulo(int angulo) { this.angulo = angulo; }

    public int getRotacion() { return rotacion; }
    public void setRotacion(int rotacion) { this.rotacion = rotacion; }

    public Drawable getDrawable() {
        return drawable;
    }
}
