package com.trivia.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;

import java.time.Instant;

/** Una partida finalizada (tabla partidas). */
@Entity
@Table(name = "partidas", indexes = @Index(name = "idx_partidas_codigo", columnList = "codigo"))
public class PartidaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Código de sala que usó la partida (puede repetirse con el tiempo). */
    @Column(nullable = false, length = 10)
    private String codigo;

    @Column(nullable = false, length = 20)
    private String tipo;

    @Column(length = 20)
    private String modalidad;

    @Column(name = "preguntas_jugadas", nullable = false)
    private int preguntasJugadas;

    @Column(length = 500)
    private String categorias;

    @Column(nullable = false, length = 20)
    private String dificultad;

    @Column(name = "fecha_fin", nullable = false)
    private Instant fechaFin;

    @Column(length = 100)
    private String ganador;

    protected PartidaEntity() {
    }

    public PartidaEntity(String codigo, String tipo, String modalidad, int preguntasJugadas, String categorias,
                         String dificultad, Instant fechaFin, String ganador) {
        this.codigo = codigo;
        this.tipo = tipo;
        this.modalidad = modalidad;
        this.preguntasJugadas = preguntasJugadas;
        this.categorias = categorias;
        this.dificultad = dificultad;
        this.fechaFin = fechaFin;
        this.ganador = ganador;
    }

    public Long getId() {
        return id;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getTipo() {
        return tipo;
    }

    public String getModalidad() {
        return modalidad;
    }

    public int getPreguntasJugadas() {
        return preguntasJugadas;
    }

    public String getCategorias() {
        return categorias;
    }

    public String getDificultad() {
        return dificultad;
    }

    public Instant getFechaFin() {
        return fechaFin;
    }

    public String getGanador() {
        return ganador;
    }
}
