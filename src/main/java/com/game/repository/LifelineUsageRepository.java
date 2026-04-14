package com.game.repository;

import com.game.domain.LifelineUsage;
import com.game.domain.enums.LifelineType;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LifelineUsageRepository extends JpaRepository<LifelineUsage, Long> {

    boolean existsByPlayer_IdAndGame_IdAndLifelineType(Long playerId, Long gameId, LifelineType lifelineType);
}
