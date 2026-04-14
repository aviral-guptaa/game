package com.game.repository;

import com.game.domain.RoundRule;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RoundRuleRepository extends JpaRepository<RoundRule, Long> {

    Optional<RoundRule> findByGame_IdAndRoundNumber(Long gameId, Integer roundNumber);

    List<RoundRule> findByGame_IdOrderByRoundNumberAsc(Long gameId);
}
