package com.game.dto;

import com.game.domain.enums.GameMode;
import com.game.domain.enums.GameStatus;

import java.time.Instant;

public record GameSummaryDto(
        Long gameId,
        String title,
        GameMode mode,
        String joinCode,
        Integer playerLimit,
        GameStatus status,
        Integer currentRound,
        Instant createdAt
) {
}
