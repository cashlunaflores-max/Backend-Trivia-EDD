package com.trivia.service;

import com.trivia.dto.Dtos.JugadorVista;
import com.trivia.dto.Dtos.Resultado;
import com.trivia.model.Modalidad;
import com.trivia.model.Partida;
import com.trivia.model.RegistroRespuesta;
import com.trivia.model.TipoPartida;

import java.time.Instant;
import java.util.List;

/**
 * Copia inmutable de una partida finalizada. Es lo que viaja por la cola hasta el hilo que la
 * guarda en la base de datos: así la partida en memoria nunca se comparte con ese hilo.
 */
public record EventoPartida(String codigo, TipoPartida tipo, Modalidad modalidad, int preguntasJugadas,
                            List<String> categorias, String dificultad, Instant fecha,
                            List<JugadorVista> clasificacion, String ganador, List<RegistroRespuesta> respuestas) {

    public static EventoPartida desde(Partida p, Resultado r) {
        return new EventoPartida(p.id, p.tipo, p.modalidad, p.jugadas.tamano(), List.copyOf(p.categorias),
                p.dificultad, r.fecha(), List.copyOf(r.clasificacion()), r.ganador(),
                p.historialRespuestas.aLista());
    }
}
