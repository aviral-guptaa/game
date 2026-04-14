package com.game.dto;

public record PlayerStatusDto(
        Long playerId,
        Long gameId,
        Long score,
        boolean active,
        Integer finalRank
) {
}
