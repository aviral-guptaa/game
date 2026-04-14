package com.game.dto;

public record PlayerDto(
        Long playerId,
        String displayName,
        Long score,
        boolean active,
        Integer finalRank
) {
}
