package com.trivia.repository;

import com.trivia.model.ParticipacionEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ParticipacionRepository extends JpaRepository<ParticipacionEntity, Long> {

    List<ParticipacionEntity> findByNombreIgnoreCase(String nombre);

    List<ParticipacionEntity> findByPartidaIdOrderByPosicionAsc(Long partidaId);
}
