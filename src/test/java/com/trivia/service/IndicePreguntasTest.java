package com.trivia.service;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.trivia.model.PreguntaEntity;
import com.trivia.repository.PreguntaRepository;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

class IndicePreguntasTest {

    private static PreguntaEntity pregunta(long id, String categoria) throws Exception {
        PreguntaEntity e = new PreguntaEntity("Pregunta " + id, "A", "B", "C", "D", 0, categoria, "easy");
        Field campo = PreguntaEntity.class.getDeclaredField("id");
        campo.setAccessible(true);
        campo.set(e, id);
        return e;
    }

    @Test
    void unIndiceVacioNoSeQuedaEnMemoriaHastaQueLleguenLasPreguntas() throws Exception {
        List<PreguntaEntity> tabla = new ArrayList<>();
        PreguntaRepository repo = PruebasUtil.repositorio(PreguntaRepository.class, Map.of("findAll", a -> tabla));
        IndicePreguntas indice = new IndicePreguntas(repo);

        assertEquals(0, indice.obtener().total());   // la base de datos aún está vacía (arranque)
        tabla.add(pregunta(1, "Arte"));              // DatosIniciales termina de cargar
        assertEquals(1, indice.obtener().total());   // se reconstruye sin esperar 10 minutos
    }

    @Test
    void invalidarHaceQueSeVeanLasPreguntasNuevas() throws Exception {
        List<PreguntaEntity> tabla = new ArrayList<>(List.of(pregunta(1, "Arte")));
        PreguntaRepository repo = PruebasUtil.repositorio(PreguntaRepository.class, Map.of("findAll", a -> tabla));
        IndicePreguntas indice = new IndicePreguntas(repo);

        assertEquals(1, indice.obtener().total());
        tabla.add(pregunta(2, "Ciencia"));
        assertEquals(1, indice.obtener().total());   // sigue usando la copia en memoria
        indice.invalidar();                          // lo que hace el admin al crear/eliminar
        assertEquals(2, indice.obtener().total());
        assertEquals(List.of("Arte", "Ciencia"), indice.obtener().categorias());
    }
}
