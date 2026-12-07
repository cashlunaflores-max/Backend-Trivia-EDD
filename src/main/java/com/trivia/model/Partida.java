package com.trivia.model;

import com.trivia.estructuras.ColaCircular;
import com.trivia.estructuras.Cola;
import com.trivia.estructuras.ListaEnlazada;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Estado de una partida en memoria. Estructuras de datos propias que usa:
 * - Cola: preguntas pendientes por jugar.
 * - ListaEnlazada: preguntas ya cerradas y respuestas dadas (historial).
 * - ColaCircular: turnos de los jugadores en la modalidad POR_TURNOS.
 */
public class Partida {

    public final String id;
    public final TipoPartida tipo;
    public final Modalidad modalidad;
    public final int totalPreguntas;
    public final int segundosPorPregunta;
    public final List<String> categorias;
    public final String dificultad;

    public EstadoPartida estado;
    public String anfitrionId;
    public String turnoActualId;
    public final List<Jugador> jugadores = new ArrayList<>();

    /** Preguntas que todavía no se han mostrado. */
    public final Cola<Pregunta> pendientes = new Cola<>();
    /** Pregunta que se está jugando ahora. */
    public Pregunta actual;
    /** Número (desde 1) de la pregunta actual; 0 mientras la sala espera. */
    public int numero = 0;
    /** Cantidad de preguntas con las que arrancó la partida. */
    public int totalReal = 0;
    /** Preguntas ya cerradas, en el orden en que se jugaron. */
    public final ListaEnlazada<Pregunta> jugadas = new ListaEnlazada<>();
    /** Ids de los jugadores activos en orden de turno (solo POR_TURNOS). */
    public final ColaCircular<String> turnos = new ColaCircular<>();
    /** Todas las respuestas dadas, en orden cronológico. */
    public final ListaEnlazada<RegistroRespuesta> historialRespuestas = new ListaEnlazada<>();

    public final Map<String, Integer> respuestas = new HashMap<>();
    public boolean preguntaCerrada = false;
    public Instant inicioPregunta;
    public Instant cierrePregunta;
    public long version = 0;

    public Instant ultimaActividad = Instant.now();
    public Instant finalizadaEn;

    public Partida(String id, TipoPartida tipo, Modalidad modalidad, int totalPreguntas, int segundosPorPregunta, List<String> categorias, String dificultad) {
        this.id = id;
        this.tipo = tipo;
        this.modalidad = modalidad;
        this.totalPreguntas = totalPreguntas;
        this.segundosPorPregunta = segundosPorPregunta;
        this.categorias = categorias;
        this.dificultad = dificultad;
    }
}
