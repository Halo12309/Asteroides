package com.example.myapplication;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class PuntuacionesActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_puntuaciones);

        // 1. Obtener la lista de puntuaciones
        AlmacenPuntuaciones almacen = new AlmacenPuntuacionesPreferencias(this);
        ArrayList<String> puntuaciones = (ArrayList<String>) almacen.listaPuntuaciones(10); // Obtenemos las 10 mejores

        // 2. Configurar el RecyclerView
        RecyclerView recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // 3. Crear y asignar el adaptador
        // (Necesitarás una clase Adaptador, te la proporciono si no la tienes)
        MiAdaptador adaptador = new MiAdaptador(this, puntuaciones);
        recyclerView.setAdapter(adaptador);
    }
}
