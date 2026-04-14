package com.game.dto;

import com.game.domain.enums.LifelineType;

public record WebSocketLifelineMessage(
        Long playerId,
        Long gameId,
        LifelineType lifelineType,
        String rejoinToken
) {
}
