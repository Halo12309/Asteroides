// Archivo: AlmacenPuntuaciones.java
package com.example.myapplication;

import java.util.List;

public interface AlmacenPuntuaciones {

    // Guarda una nueva puntuación.
    void guardarPuntuacion(int puntos, String nombre, long fecha);

    // Devuelve una lista de puntuaciones.
    List<String> listaPuntuaciones(int cantidad);
}
