package com.trivia.model;

import java.util.List;

/** Pregunta lista para jugar (copia inmutable guardada en el índice en memoria). */
public record Pregunta(int id, String texto, List<String> opciones, int correcta, String categoria, String dificultad) {
}
