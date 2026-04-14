package com.game.repository;

import com.game.domain.AnswerSubmission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface AnswerSubmissionRepository extends JpaRepository<AnswerSubmission, Long> {

    boolean existsByPlayer_IdAndQuestion_Id(Long playerId, Long questionId);

    Optional<AnswerSubmission> findByPlayer_IdAndQuestion_Id(Long playerId, Long questionId);

    List<AnswerSubmission> findByQuestion_Id(Long questionId);

    @Query("""
            select coalesce(sum(a.pointsAwarded), 0)
            from AnswerSubmission a
            where a.player.id = :playerId
            and a.question.game.id = :gameId
            and a.question.roundNumber = :roundNumber
            """)
    long sumPointsByPlayerAndRound(@Param("playerId") Long playerId,
                                   @Param("gameId") Long gameId,
                                   @Param("roundNumber") Integer roundNumber);

    @Query("""
            select a
            from AnswerSubmission a
            where a.question.game.id = :gameId
            and a.question.roundNumber = :roundNumber
            """)
    List<AnswerSubmission> findByGameAndRound(@Param("gameId") Long gameId, @Param("roundNumber") Integer roundNumber);
}
