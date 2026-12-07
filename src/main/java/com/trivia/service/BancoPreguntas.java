package com.trivia.service;

import com.trivia.model.Pregunta;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Selección de preguntas para las partidas. Antes consultaba la base de datos con findAll()
 * en cada operación; ahora lee del índice en memoria (IndicePreguntas).
 */
@Component
public class BancoPreguntas {

    private final IndicePreguntas indice;

    public BancoPreguntas(IndicePreguntas indice) {
        this.indice = indice;
    }

    public List<String> categorias() {
        return indice.obtener().categorias();
    }

    public int disponibles(List<String> categorias, String dificultad) {
        return indice.obtener().filtrar(categorias, dificultad).size();
    }

    public List<Pregunta> seleccionar(int cantidad, List<String> categorias, String dificultad) {
        List<Pregunta> candidatas = indice.obtener().filtrar(categorias, dificultad);
        Collections.shuffle(candidatas);
        return new ArrayList<>(candidatas.subList(0, Math.min(cantidad, candidatas.size())));
    }

    /** Búsqueda por id en la tabla hash: O(1). Devuelve null si no existe. */
    public Pregunta buscar(long id) {
        return indice.obtener().buscar(id);
    }

    public IndicePreguntas.Instantanea instantanea() {
        return indice.obtener();
    }

    /** Debe llamarse cuando se crea o elimina una pregunta. */
    public void invalidar() {
        indice.invalidar();
    }
}
