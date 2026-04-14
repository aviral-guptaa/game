package com.game.repository;

import com.game.domain.Player;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PlayerRepository extends JpaRepository<Player, Long> {

    long countByGame_Id(Long gameId);

    List<Player> findByGame_IdOrderByScoreDescDisplayNameAsc(Long gameId);

    List<Player> findByGame_IdAndActiveTrueOrderByScoreDescDisplayNameAsc(Long gameId);

    Optional<Player> findByGame_IdAndDisplayNameIgnoreCase(Long gameId, String displayName);

    Optional<Player> findByRejoinToken(String rejoinToken);

    List<Player> findByGame_Id(Long gameId);
}
