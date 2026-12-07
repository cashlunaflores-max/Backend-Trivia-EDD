package com.trivia.repository;

import com.trivia.model.RespuestaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface RespuestaRepository extends JpaRepository<RespuestaEntity, Long> {

    List<RespuestaEntity> findByPartidaIdOrderByIdAsc(Long partidaId);

    @Query("SELECT r.preguntaId AS preguntaId, COUNT(r) AS total, "
            + "SUM(CASE WHEN r.correcta = true THEN 1 ELSE 0 END) AS aciertos "
            + "FROM RespuestaEntity r GROUP BY r.preguntaId")
    List<AgregadoPregunta> agregadoPorPregunta();

    /** Resumen de cuántas veces se respondió una pregunta y cuántas fueron aciertos. */
    interface AgregadoPregunta {
        Long getPreguntaId();

        Long getTotal();

        Long getAciertos();
    }
}
