package com.trivia.dto;

import java.util.List;

/** DTOs de los endpoints nuevos (ranking y estadísticas). No tocan los DTOs existentes. */
public final class EstadisticasDtos {

    private EstadisticasDtos() {
    }

    public record RankingEntrada(int posicion, String nombre, int partidas, int victorias, int puntosTotales,
                                 int mejorPuntaje) {
    }

    public record EstadisticasJugador(String nombre, int partidas, int victorias, int puntosTotales,
                                      int mejorPuntaje, double promedioPuntos, int respondidas, int aciertos,
                                      double porcentajeAcierto, int posicionRanking) {
    }

    public record RespuestaDetalle(long preguntaId, String pregunta, String jugador, int opcion, boolean correcta,
                                   long tiempoMs) {
    }

    public record PreguntaEstadistica(long preguntaId, String pregunta, String categoria, String dificultad,
                                      int respuestas, int aciertos, double porcentajeError) {
    }

    public record CategoriaEstructura(String nombre, int total, int easy, int medium, int hard) {
    }

    public record EstructurasVista(int totalPreguntas, int alturaArbol, List<CategoriaEstructura> categorias,
                                   int tamanoTablaHash, int capacidadTablaHash, double factorCargaTablaHash,
                                   int eventosPendientesDeGuardar) {
    }
}
