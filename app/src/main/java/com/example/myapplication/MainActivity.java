package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

// Los imports de permisos no son necesarios para el almacenamiento interno.
public class MainActivity extends AppCompatActivity {

    private AlmacenPuntuaciones almacen;
    private static final int ACTIV_JUEGO = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // --- ¡AQUÍ ESTÁ EL ÚNICO CAMBIO NECESARIO! ---
        // Seleccionamos la nueva clase que trabaja con XML y SAX.
        almacen = new AlmacenPuntuacionesXML_SAX(this);

        startService(new Intent(this, ServicioMusica.class));
    }

    // --- Gestión del resultado del juego ---
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == ACTIV_JUEGO && resultCode == RESULT_OK && data != null) {
            int puntuacion = data.getExtras().getInt("puntuacion", 0);

            // Esta llamada ahora SÍ FUNCIONA. Guardará la puntuación en el fichero XML.
            almacen.guardarPuntuacion(puntuacion, "Jugador", System.currentTimeMillis());

            // Después de guardar, lanzamos la pantalla de puntuaciones para ver el resultado.
            lanzarPuntuaciones(null);
        }
    }

    // --- El resto de tus métodos (lanzarJuego, menús, etc.) no necesitan cambios ---

    public void lanzarJuego(View view) {
        Intent i = new Intent(this, Juego.class);
        startActivityForResult(i, ACTIV_JUEGO);
    }

    public void lanzarConfiguracion(View view) {
        Toast.makeText(this, "Función de configuración no implementada", Toast.LENGTH_SHORT).show();
    }

    public void lanzarAcercaDe(View view) {
        Intent i = new Intent(this, AcercaDe.class);
        startActivity(i);
    }

    public void salir(View view) {
        finish();
    }

    public void iniciarServicio(View view) {
        startService(new Intent(this, ServicioMusica.class));
    }

    public void detenerServicio(View view) {
        stopService(new Intent(this, ServicioMusica.class));
    }

    public void lanzarPuntuaciones(View view) {
        Intent i = new Intent(this, PuntuacionesActivity.class);
        startActivity(i);
    }

    // Aquí puedes añadir los métodos de menú, etc. si los necesitas.
    // ...
}
