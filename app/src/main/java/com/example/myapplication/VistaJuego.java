package com.example.myapplication;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.ShapeDrawable;
import android.graphics.drawable.shapes.PathShape;
import android.graphics.drawable.shapes.RectShape;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.util.AttributeSet;
import android.util.Log;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;

import androidx.appcompat.content.res.AppCompatResources;

import java.util.List;
import java.util.Vector;

public class VistaJuego extends View implements SensorEventListener {

    // --- Miembros de la Clase ---
    // Nave
    private Grafico nave;
    private int giroNave;
    private double aceleracionNave;
    private static final int MAX_VELOCIDAD_NAVE = 20;
    private static final int PASO_GIRO_NAVE = 5;
    private static final float PASO_ACELERACION_NAVE = 0.5f;

    // Asteroides
    private List<Grafico> asteroides;
    private final int numAsteroides = 5;
    private final int numFragmentos = 3;
    private final Drawable[] drawableAsteroide = new Drawable[3];

    // Misiles
    private List<Grafico> misiles;
    private Drawable drawableMisil;
    private static final int PASO_VELOCIDAD_MISIL = 12;

    // Hilo y Tiempo
    private final ThreadJuego thread = new ThreadJuego();
    private static final int PERIODO_PROCESO = 50;
    private long ultimoProceso = 0;

    // Controles y Sensores
    private SensorManager mSensorManager;
    private boolean usarSensores;
    private boolean usarTeclado;
    private boolean usarTactil;

    // Juego
    private int puntuacion = 0;
    private Activity padre;
    private final Object lock = new Object();

    public VistaJuego(Context context, AttributeSet attrs) {
        super(context, attrs);

        // --> CORRECCIÓN CLAVE 1: La vista debe tener "foco" para recibir eventos de teclado.
        setFocusable(true);
        setFocusableInTouchMode(true);

        SharedPreferences pref = PreferenceManager.getDefaultSharedPreferences(getContext());
        usarTeclado = pref.getBoolean("pref_teclado", true);
        usarTactil = pref.getBoolean("pref_tactil", true);
        usarSensores = pref.getBoolean("pref_sensores", false);

        // --- Carga de gráficos ---
        if (pref.getString("graficos", "1").equals("0")) {
            // Gráficos vectoriales
            Path pathAsteroide = new Path();
            pathAsteroide.moveTo(0.3f, 0.0f); pathAsteroide.lineTo(0.6f, 0.0f);
            pathAsteroide.lineTo(0.8f, 0.3f); pathAsteroide.lineTo(1.0f, 0.4f);
            pathAsteroide.lineTo(0.8f, 0.6f); pathAsteroide.lineTo(0.9f, 0.9f);
            pathAsteroide.lineTo(0.8f, 1.0f); pathAsteroide.lineTo(0.4f, 1.0f);
            pathAsteroide.lineTo(0.0f, 0.6f); pathAsteroide.lineTo(0.0f, 0.2f);
            pathAsteroide.lineTo(0.3f, 0.0f);

            for (int i = 0; i < 3; i++) {
                ShapeDrawable dAsteroide = new ShapeDrawable(new PathShape(pathAsteroide, 1, 1));
                dAsteroide.getPaint().setColor(Color.WHITE);
                dAsteroide.getPaint().setStyle(Paint.Style.STROKE);
                dAsteroide.setIntrinsicWidth(50 - i * 14);
                dAsteroide.setIntrinsicHeight(50 - i * 14);
                drawableAsteroide[i] = dAsteroide;
            }

            ShapeDrawable dMisil = new ShapeDrawable(new RectShape());
            dMisil.getPaint().setColor(Color.WHITE);
            dMisil.getPaint().setStyle(Paint.Style.FILL_AND_STROKE);
            dMisil.setIntrinsicWidth(15);
            dMisil.setIntrinsicHeight(3);
            drawableMisil = dMisil;
            setBackgroundColor(Color.BLACK);

        } else {
            // Gráficos con imágenes (bitmaps)
            drawableAsteroide[0] = AppCompatResources.getDrawable(context, R.drawable.asteroide1);
            drawableAsteroide[1] = AppCompatResources.getDrawable(context, R.drawable.asteroide2);
            drawableAsteroide[2] = AppCompatResources.getDrawable(context, R.drawable.asteroide3);
            drawableMisil = AppCompatResources.getDrawable(context, R.drawable.misil1);
        }

        Drawable drawableNave = AppCompatResources.getDrawable(context, R.drawable.nave1);
        nave = new Grafico(this, drawableNave);


        asteroides = new Vector<>();
        misiles = new Vector<>();

        for (int i = 0; i < numAsteroides; i++) {
            Grafico asteroide = new Grafico(this, drawableAsteroide[0]);
            asteroide.setIncY(Math.random() * 4 - 2);
            asteroide.setIncX(Math.random() * 4 - 2);
            asteroide.setAngulo((int) (Math.random() * 360));
            asteroide.setRotacion((int) (Math.random() * 8 - 4));
            asteroides.add(asteroide);
        }

        if (usarSensores) {
            mSensorManager = (SensorManager) context.getSystemService(Context.SENSOR_SERVICE);
            // ... (código de sensores)
        }
    }

    @Override
    protected void onSizeChanged(int ancho, int alto, int ancho_anter, int alto_anter) {
        super.onSizeChanged(ancho, alto, ancho_anter, alto_anter);
        nave.setCenX(ancho / 2);
        nave.setCenY(alto / 2);
        for (Grafico asteroide : asteroides) {
            do {
                asteroide.setCenX((int) (Math.random() * ancho));
                asteroide.setCenY((int) (Math.random() * alto));
            } while (asteroide.distancia(nave) < (ancho + alto) / 5);
        }
        ultimoProceso = System.currentTimeMillis();
        thread.start();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        synchronized (lock) {
            if (nave != null) nave.dibujaGrafico(canvas);
            for (Grafico asteroide : asteroides) {
                asteroide.dibujaGrafico(canvas);
            }
            for (Grafico misil : misiles) {
                misil.dibujaGrafico(canvas);
            }
        }
    }


    protected void actualizaFisica() {
        long ahora = System.currentTimeMillis();
        if (ultimoProceso + PERIODO_PROCESO > ahora) return;
        double factorMov = (ahora - ultimoProceso) / (double) PERIODO_PROCESO;
        ultimoProceso = ahora;

        nave.setAngulo((int) (nave.getAngulo() + giroNave * factorMov));
        double nIncX = nave.getIncX() + aceleracionNave * Math.cos(Math.toRadians(nave.getAngulo())) * factorMov;
        double nIncY = nave.getIncY() + aceleracionNave * Math.sin(Math.toRadians(nave.getAngulo())) * factorMov;

        if (Math.hypot(nIncX, nIncY) <= MAX_VELOCIDAD_NAVE) {
            nave.setIncX(nIncX);
            nave.setIncY(nIncY);
        }
        nave.incrementaPos(factorMov);

        synchronized (lock) {
            for (Grafico asteroide : asteroides) {
                asteroide.incrementaPos(factorMov);
            }

            // --> CORRECCIÓN: Iterar sobre una COPIA de las listas para evitar ConcurrentModificationException.
            // Se crea una nueva lista en cada ciclo, lo cual es seguro.
            for (Grafico misil : new Vector<>(misiles)) {
                misil.incrementaPos(factorMov);

                // Comprobar si el misil se sale de la pantalla
                if (misil.getCenX() < 0 || misil.getCenX() > getWidth() || misil.getCenY() < 0 || misil.getCenY() > getHeight()) {
                    misiles.remove(misil); // Modificamos la lista original, no la copia
                    continue; // Pasamos al siguiente misil
                }

                // Iteramos sobre una copia de los asteroides también
                for (Grafico asteroide : new Vector<>(asteroides)) {
                    if (misil.verificaColision(asteroide)) {
                        // Si hay colisión, modificamos las listas originales
                        destruyeAsteroide(asteroide);
                        misiles.remove(misil);
                        puntuacion += 1000;
                        break; // Salimos del bucle de asteroides, ya que el misil ya fue destruido
                    }
                }
            }

            // La colisión de la nave con los asteroides ya estaba bien, pero la mantenemos dentro del `lock`
            for (Grafico asteroide : asteroides) {
                if (asteroide.verificaColision(nave)) {
                    salir();
                    break;
                }
            }
        }
    }


    private void destruyeAsteroide(Grafico asteroide) {
        asteroides.remove(asteroide);
        Drawable drawableActual = asteroide.getDrawable();

        if (drawableActual != drawableAsteroide[2]) {
            int indiceSiguienteTamano;
            if (drawableActual == drawableAsteroide[0]) {
                indiceSiguienteTamano = 1;
            } else {
                indiceSiguienteTamano = 2;
            }
            for (int i = 0; i < numFragmentos; i++) {
                Grafico fragmento = new Grafico(this, drawableAsteroide[indiceSiguienteTamano]);
                fragmento.setCenX(asteroide.getCenX());
                fragmento.setCenY(asteroide.getCenY());
                fragmento.setIncX(Math.random() * 7 - 3.5);
                fragmento.setIncY(Math.random() * 7 - 3.5);
                fragmento.setAngulo((int) (Math.random() * 360));
                fragmento.setRotacion((int) (Math.random() * 8 - 4));
                asteroides.add(fragmento);
            }
        }
        if (asteroides.isEmpty()) {
            salir();
        }
    }

    private void activaMisil() {
        Log.d("VistaJuego", "Disparando misil!");
        Grafico nuevoMisil = new Grafico(this, drawableMisil);
        nuevoMisil.setCenX(nave.getCenX());
        nuevoMisil.setCenY(nave.getCenY());
        nuevoMisil.setAngulo(nave.getAngulo());
        nuevoMisil.setIncX(Math.cos(Math.toRadians(nuevoMisil.getAngulo())) * PASO_VELOCIDAD_MISIL);
        nuevoMisil.setIncY(Math.sin(Math.toRadians(nuevoMisil.getAngulo())) * PASO_VELOCIDAD_MISIL);
        misiles.add(nuevoMisil);
    }

    // --> CORRECCIÓN CLAVE 2: Lógica de controles separada y funcional
    @Override
    public boolean onKeyDown(int codigoTecla, KeyEvent evento) {
        if (!usarTeclado) return false;
        switch (codigoTecla) {
            case KeyEvent.KEYCODE_DPAD_UP:
                aceleracionNave = +PASO_ACELERACION_NAVE;
                break;
            case KeyEvent.KEYCODE_DPAD_LEFT:
                giroNave = -PASO_GIRO_NAVE;
                break;
            case KeyEvent.KEYCODE_DPAD_RIGHT:
                giroNave = +PASO_GIRO_NAVE;
                break;
            case KeyEvent.KEYCODE_DPAD_CENTER:
            case KeyEvent.KEYCODE_SPACE:
            case KeyEvent.KEYCODE_ENTER:
                activaMisil();
                break;
            default:
                return false; // No procesamos otras teclas
        }
        return true; // Indicamos que hemos procesado la tecla
    }

    @Override
    public boolean onKeyUp(int codigoTecla, KeyEvent evento) {
        if (!usarTeclado) return false;
        switch (codigoTecla) {
            case KeyEvent.KEYCODE_DPAD_UP:
                aceleracionNave = 0;
                break;
            case KeyEvent.KEYCODE_DPAD_LEFT:
            case KeyEvent.KEYCODE_DPAD_RIGHT:
                giroNave = 0;
                break;
            default:
                return false;
        }
        return true;
    }

    private float mX=0, mY=0;
    private boolean disparo;

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (!usarTactil) return false;
        super.onTouchEvent(event);
        float x = event.getX();
        float y = event.getY();
        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                disparo = true;
                break;
            case MotionEvent.ACTION_MOVE:
                float dx = Math.abs(x - mX);
                float dy = Math.abs(y - mY);
                if (dy < 6 && dx > 6) {
                    giroNave = Math.round((x - mX) / 2);
                    disparo = false;
                } else if (dx < 6 && dy > 6) {
                    aceleracionNave = Math.round((mY - y) / 25);
                    disparo = false;
                }
                break;
            case MotionEvent.ACTION_UP:
                giroNave = 0;
                aceleracionNave = 0;
                if (disparo) activaMisil();
                break;
        }
        mX = x; mY = y;
        return true;
    }

    @Override public void onAccuracyChanged(Sensor sensor, int accuracy) {}
    @Override public void onSensorChanged(SensorEvent event) { /* ...código original... */ }
    public void setPadre(Activity padre) { this.padre = padre; }
    public ThreadJuego getThread() { return thread; }
    public void activarSensores() { /* ...código original... */ }
    public void desactivarSensores() { /* ...código original... */ }
    private void salir() {
        thread.detener();
        if (padre != null) {
            Bundle bundle = new Bundle();
            bundle.putInt("puntuacion", puntuacion);
            Intent intent = new Intent();
            intent.putExtras(bundle);
            padre.setResult(Activity.RESULT_OK, intent);
            padre.finish();
        }
    }

    // --> CORRECCIÓN CLAVE 3: El hilo debe estar bien gestionado
    class ThreadJuego extends Thread {
        private boolean pausa, corriendo;
        public synchronized void pausar() { pausa = true; }
        public synchronized void reanudar() { pausa = false; notify(); }
        public void detener() {
            corriendo = false;
            if (pausa) reanudar();
        }

        @Override public void run() {
            corriendo = true;
            while (corriendo) {
                if (!pausa) {
                    actualizaFisica();
                }
                // El postInvalidate debe estar fuera del `synchronized` para evitar bloqueos
                postInvalidate();
                try {
                    Thread.sleep(PERIODO_PROCESO);
                } catch (InterruptedException e) {  }
            }
        }
    }
}
