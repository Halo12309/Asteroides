package com.example.myapplication;

import android.content.Context;
import android.os.Environment;
import android.util.Log;
import android.widget.Toast;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

public class AlmacenPuntuacionesFicheroExtApl implements AlmacenPuntuaciones {

    private final Context context;

    public AlmacenPuntuacionesFicheroExtApl(Context context) {
        this.context = context;
    }

    // --- ¡AQUÍ ESTÁ EL CAMBIO FUNDAMENTAL! ---
    private File getFichero() {
        // Comprobar si el almacenamiento externo está disponible
        if (!Environment.MEDIA_MOUNTED.equals(Environment.getExternalStorageState())) {
            Log.e("Asteroides", "Almacenamiento externo no disponible.");
            return null;
        }

        // Usamos context.getExternalFilesDir(null) para obtener la ruta a la
        // carpeta específica de nuestra app en la memoria externa.
        // Ejemplo: /storage/emulated/0/Android/data/com.example.myapplication/files
        File dir = context.getExternalFilesDir(null);

        // Creamos el fichero dentro de esa carpeta.
        return new File(dir, "puntuaciones.txt");
    }

    @Override
    public void guardarPuntuacion(int puntos, String nombre, long fecha) {
        String stadoSD = Environment.getExternalStorageState();
        if (!stadoSD.equals(Environment.MEDIA_MOUNTED)) {
            Toast.makeText(context, "No puedo escribir en la memoria externa", Toast.LENGTH_LONG).show();
            return;
        }

        try {
            File f = getFichero();
            if (f == null) {
                Log.e("Asteroides", "No se pudo obtener el fichero para guardar.");
                return;
            }

            // Si el directorio no existe, lo creamos.
            if (!f.getParentFile().exists()) {
                f.getParentFile().mkdirs();
            }

            FileOutputStream fos = new FileOutputStream(f, true);
            String texto = puntos + " " + nombre + "\n";
            fos.write(texto.getBytes());
            fos.close();
        } catch (Exception e) {
            Log.e("Asteroides", "Error al escribir en fichero externo de la app", e);
        }
    }

    @Override
    public List<String> listaPuntuaciones(int cantidad) {
        List<String> result = new ArrayList<>();
        String stadoSD = Environment.getExternalStorageState();
        if (!stadoSD.equals(Environment.MEDIA_MOUNTED) && !stadoSD.equals(Environment.MEDIA_MOUNTED_READ_ONLY)) {
            Toast.makeText(context, "No puedo leer en la memoria externa", Toast.LENGTH_LONG).show();
            return result;
        }

        try {
            File f = getFichero();
            if (f == null || !f.exists()) {
                return result;
            }

            FileInputStream fis = new FileInputStream(f);
            BufferedReader entrada = new BufferedReader(new InputStreamReader(fis));

            String linea;
            int n = 0;
            do {
                linea = entrada.readLine();
                if (linea != null) {
                    result.add(linea);
                    n++;
                }
            } while (n < cantidad && linea != null);
            entrada.close();
        } catch (Exception e) {
            Log.e("Asteroides", "Error al leer del fichero externo de la app", e);
        }
        return result;
    }
}
