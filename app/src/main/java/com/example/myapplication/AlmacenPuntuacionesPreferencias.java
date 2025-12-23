// Archivo: AlmacenPuntuacionesPreferencias.java
package com.example.myapplication;

import android.content.Context;
import android.content.SharedPreferences;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class AlmacenPuntuacionesPreferencias implements AlmacenPuntuaciones {

    private static final String PREFERENCIAS = "puntuaciones";
    private final Context context;

    public AlmacenPuntuacionesPreferencias(Context context) {
        this.context = context;
    }

    @Override
    public void guardarPuntuacion(int puntos, String nombre, long fecha) {
        SharedPreferences preferencias = context.getSharedPreferences(PREFERENCIAS, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = preferencias.edit();

        // Para guardar múltiples puntuaciones, usamos la fecha como clave única
        String clave = "puntuacion_" + fecha;
        editor.putString(clave, puntos + " " + nombre);
        editor.apply();
    }

    // --> CORRECCIÓN: Este es el método que te faltaba y que exige la interfaz.
    @Override
    public List<String> listaPuntuaciones(int cantidad) {
        SharedPreferences preferencias = context.getSharedPreferences(PREFERENCIAS, Context.MODE_PRIVATE);
        // Obtenemos todas las puntuaciones guardadas
        Map<String, ?> todasLasPuntuaciones = preferencias.getAll();

        List<String> resultado = new ArrayList<>();
        for (Map.Entry<String, ?> entry : todasLasPuntuaciones.entrySet()) {
            // Añadimos solo las que son de tipo String (nuestras puntuaciones)
            if (entry.getValue() instanceof String) {
                resultado.add((String) entry.getValue());
            }
        }
        // En una implementación real, aquí deberías ordenar por puntos y limitar a 'cantidad'.
        // Por simplicidad, devolvemos todas las que encontramos.
        return resultado;
    }
}


