package com.trivia.model;

public class Jugador {
    public final String id;
    public final String nombre;
    public final String token;
    public int puntos;
    public boolean activo = true;

    public Jugador(String id, String nombre, String token) {
        this.id = id;
        this.nombre = nombre;
        this.token = token;
        this.puntos = 0;
    }
}
