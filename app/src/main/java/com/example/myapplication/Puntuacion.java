package com.example.myapplication;

public class Puntuacion {
    private int puntos;
    private String nombre;
    private long fecha;

    public Puntuacion(int puntos, String nombre, long fecha) {
        this.puntos = puntos;
        this.nombre = nombre;
        this.fecha = fecha;
    }


    public int getPuntos() {
        return puntos;
    }

    public String getNombre() {
        return nombre;
    }

    public long getFecha() {
        return fecha;
    }


    public void setPuntos(int puntos) {
        this.puntos = puntos;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public void setFecha(long fecha) {
        this.fecha = fecha;
    }
}
