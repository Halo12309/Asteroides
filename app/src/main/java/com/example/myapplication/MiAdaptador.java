// Archivo: MiAdaptador.java
package com.example.myapplication;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class MiAdaptador extends RecyclerView.Adapter<MiAdaptador.ViewHolder> {

    private final List<String> listaPuntuaciones;
    private final LayoutInflater inflador;

    public MiAdaptador(Context contexto, List<String> listaPuntuaciones) {
        this.listaPuntuaciones = listaPuntuaciones;
        this.inflador = LayoutInflater.from(contexto);
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Inflamos el layout para un elemento individual de la lista
        View view = inflador.inflate(R.layout.elemento_puntuacion, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        // Obtenemos la puntuación de la lista y la asignamos a los TextViews
        String puntuacion = listaPuntuaciones.get(position);
        holder.titulo.setText(puntuacion);

        // Lógica para asignar un ícono según la posición (ej: medallas)
        switch (position) {
            case 0:
                holder.icono.setImageResource(R.drawable.asteroide1); // Icono para el 1º
                break;
            case 1:
                holder.icono.setImageResource(R.drawable.asteroide2); // Icono para el 2º
                break;
            default:
                holder.icono.setImageResource(R.drawable.asteroide3); // Icono para el resto
                break;
        }
    }

    @Override
    public int getItemCount() {
        return listaPuntuaciones.size();
    }

    // El ViewHolder contiene las referencias a los views de cada elemento
    public static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView titulo;
        final TextView subtitulo;
        final ImageView icono;

        ViewHolder(View itemView) {
            super(itemView);
            titulo = itemView.findViewById(R.id.titulo);
            subtitulo = itemView.findViewById(R.id.subtitulo);
            icono = itemView.findViewById(R.id.icono);
        }
    }
}
