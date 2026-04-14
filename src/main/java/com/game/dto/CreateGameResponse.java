package com.game.dto;

public record CreateGameResponse(
        Long gameId,
        String joinCode,
        String adminToken,
        GameSummaryDto game
) {
}
