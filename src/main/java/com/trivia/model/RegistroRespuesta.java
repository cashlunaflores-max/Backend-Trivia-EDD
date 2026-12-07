package com.trivia.model;

/** Una respuesta dada por un jugador durante una partida (se guarda en una lista enlazada). */
public record RegistroRespuesta(int preguntaId, String jugadorId, String jugadorNombre, int opcion,
                                boolean correcta, long tiempoMs) {
}
