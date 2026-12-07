package com.trivia.repository;

import com.trivia.model.PartidaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PartidaRepository extends JpaRepository<PartidaEntity, Long> {

    /** Si un código se reutilizó, devuelve la partida más reciente. */
    Optional<PartidaEntity> findFirstByCodigoOrderByIdDesc(String codigo);

    List<PartidaEntity> findTop100ByOrderByIdDesc();
}
