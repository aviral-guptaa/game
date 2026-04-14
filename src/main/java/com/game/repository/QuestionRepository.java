package com.game.repository;

import com.game.domain.Question;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface QuestionRepository extends JpaRepository<Question, Long> {

    List<Question> findByGame_IdOrderByRoundNumberAscIdAsc(Long gameId);

    List<Question> findByGame_IdAndRoundNumberOrderByIdAsc(Long gameId, Integer roundNumber);

    Optional<Question> findByGame_IdAndId(Long gameId, Long id);
}
