package com.game.dto;

public record JoinGameResponse(
        Long playerId,
        String rejoinToken,
        GameSummaryDto game,
        ActiveGameStateDto gameState
) {
}
