package com.trivia.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;

/**
 * Qué hizo un jugador en una partida (tabla participaciones). Guarda también el tipo y la
 * dificultad de la partida para poder filtrar el ranking sin hacer joins.
 */
@Entity
@Table(name = "participaciones", indexes = {
        @Index(name = "idx_participaciones_partida", columnList = "partida_id"),
        @Index(name = "idx_participaciones_nombre", columnList = "nombre")
})
public class ParticipacionEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "partida_id", nullable = false)
    private Long partidaId;

    @Column(nullable = false, length = 100)
    private String nombre;

    @Column(nullable = false)
    private int puntos;

    @Column(nullable = false)
    private int posicion;

    @Column(nullable = false)
    private boolean activo;

    @Column(nullable = false)
    private int respondidas;

    @Column(nullable = false)
    private int aciertos;

    @Column(nullable = false, length = 20)
    private String tipo;

    @Column(nullable = false, length = 20)
    private String dificultad;

    protected ParticipacionEntity() {
    }

    public ParticipacionEntity(Long partidaId, String nombre, int puntos, int posicion, boolean activo,
                               int respondidas, int aciertos, String tipo, String dificultad) {
        this.partidaId = partidaId;
        this.nombre = nombre;
        this.puntos = puntos;
        this.posicion = posicion;
        this.activo = activo;
        this.respondidas = respondidas;
        this.aciertos = aciertos;
        this.tipo = tipo;
        this.dificultad = dificultad;
    }

    public Long getId() {
        return id;
    }

    public Long getPartidaId() {
        return partidaId;
    }

    public String getNombre() {
        return nombre;
    }

    public int getPuntos() {
        return puntos;
    }

    public int getPosicion() {
        return posicion;
    }

    public boolean isActivo() {
        return activo;
    }

    public int getRespondidas() {
        return respondidas;
    }

    public int getAciertos() {
        return aciertos;
    }

    public String getTipo() {
        return tipo;
    }

    public String getDificultad() {
        return dificultad;
    }
}
