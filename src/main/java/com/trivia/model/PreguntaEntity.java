package com.trivia.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.util.List;

@Entity
@Table(name = "preguntas")
public class PreguntaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 500)
    private String texto;

    @Column(name = "opcion_a", nullable = false)
    private String opcionA;

    @Column(name = "opcion_b", nullable = false)
    private String opcionB;

    @Column(name = "opcion_c", nullable = false)
    private String opcionC;

    @Column(name = "opcion_d", nullable = false)
    private String opcionD;

    @Column(nullable = false)
    private int correcta;

    @Column(nullable = false, length = 100)
    private String categoria;

    @Column(nullable = false, columnDefinition = "VARCHAR(20) NOT NULL DEFAULT 'medium'")
    private String dificultad;

    protected PreguntaEntity() {
    }

    public PreguntaEntity(String texto, String a, String b, String c, String d, int correcta, String categoria, String dificultad) {
        this.texto = texto;
        this.opcionA = a;
        this.opcionB = b;
        this.opcionC = c;
        this.opcionD = d;
        this.correcta = correcta;
        this.categoria = categoria;
        this.dificultad = dificultad;
    }

    public Long getId() {
        return id;
    }

    public String getTexto() {
        return texto;
    }

    public List<String> getOpciones() {
        return List.of(opcionA, opcionB, opcionC, opcionD);
    }

    public int getCorrecta() {
        return correcta;
    }

    public String getCategoria() {
        return categoria;
    }

    public String getDificultad() {
        return dificultad;
    }

    public void setDificultad(String dificultad) {
        this.dificultad = dificultad;
    }
}
