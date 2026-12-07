package com.trivia.repository;

import com.trivia.model.PreguntaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface PreguntaRepository extends JpaRepository<PreguntaEntity, Long> {

    boolean existsByTexto(String texto);

    Optional<PreguntaEntity> findByTexto(String texto);

    @Query("SELECT DISTINCT p.categoria FROM PreguntaEntity p ORDER BY p.categoria")
    List<String> categorias();
}
