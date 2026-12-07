package com.trivia.dto;

import com.trivia.model.EstadoPartida;
import com.trivia.model.Modalidad;
import com.trivia.model.TipoPartida;

import java.time.Instant;
import java.util.List;

public final class Dtos {

    private Dtos() {
    }

    public record CrearPartidaRequest(String nombre, TipoPartida tipo, Modalidad modalidad, Integer totalPreguntas,
                                      Integer segundosPorPregunta, List<String> categorias, String dificultad) {
    }

    public record UnirseRequest(String nombre) {
    }

    public record RespuestaRequest(int opcion) {
    }

    public record JugadorVista(String id, String nombre, int puntos, boolean activo) {
    }

    public record SesionJugador(String jugadorId, String token, PartidaVista partida) {
    }

    public record PartidaVista(String id, TipoPartida tipo, Modalidad modalidad, EstadoPartida estado,
                               String anfitrionId, List<JugadorVista> jugadores, int preguntaActual,
                               int totalPreguntas, String turnoJugadorId, boolean preguntaCerrada,
                               int segundosPorPregunta, long segundosRestantes, Integer opcionCorrecta,
                               long version, List<String> categorias, String dificultad) {
    }

    public record PreguntaVista(int numero, int total, String texto, List<String> opciones, String categoria,
                                String turnoJugadorId, List<String> respondieron, long segundosRestantes) {
    }

    public record RespuestaResultado(boolean correcta, int opcionCorrecta, int puntosGanados, boolean preguntaCerrada,
                                     boolean quedanPreguntas, List<JugadorVista> puntuaciones) {
    }

    public record Resultado(String partidaId, TipoPartida tipo, Modalidad modalidad, Instant fecha,
                            List<JugadorVista> clasificacion, String ganador) {
    }

    public record PreguntaRequest(String texto, List<String> opciones, Integer correcta, String categoria, String dificultad) {
    }

    public record PreguntaAdminVista(long id, String texto, List<String> opciones, int correcta, String categoria, String dificultad) {
    }

    public record CategoriaVista(String id, String nombre) {
    }

    public record PreguntaAleatoriaVista(long id, String category, String question, List<String> options, String difficulty) {
    }

    public record VerificarRequest(Long preguntaId, String respuesta) {
    }

    public record VerificarResultado(boolean correcta, String respuestaCorrecta) {
    }

    public record ErrorRespuesta(String error) {
    }
}
