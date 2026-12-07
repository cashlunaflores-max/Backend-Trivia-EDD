package com.trivia.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;

/** Cada respuesta dada en una partida (tabla respuestas). */
@Entity
@Table(name = "respuestas", indexes = {
        @Index(name = "idx_respuestas_partida", columnList = "partida_id"),
        @Index(name = "idx_respuestas_pregunta", columnList = "pregunta_id")
})
public class RespuestaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "partida_id", nullable = false)
    private Long partidaId;

    @Column(name = "pregunta_id", nullable = false)
    private Long preguntaId;

    @Column(nullable = false, length = 100)
    private String jugador;

    @Column(nullable = false)
    private int opcion;

    @Column(nullable = false)
    private boolean correcta;

    @Column(name = "tiempo_ms", nullable = false)
    private long tiempoMs;

    protected RespuestaEntity() {
    }

    public RespuestaEntity(Long partidaId, Long preguntaId, String jugador, int opcion, boolean correcta, long tiempoMs) {
        this.partidaId = partidaId;
        this.preguntaId = preguntaId;
        this.jugador = jugador;
        this.opcion = opcion;
        this.correcta = correcta;
        this.tiempoMs = tiempoMs;
    }

    public Long getId() {
        return id;
    }

    public Long getPartidaId() {
        return partidaId;
    }

    public Long getPreguntaId() {
        return preguntaId;
    }

    public String getJugador() {
        return jugador;
    }

    public int getOpcion() {
        return opcion;
    }

    public boolean isCorrecta() {
        return correcta;
    }

    public long getTiempoMs() {
        return tiempoMs;
    }
}
