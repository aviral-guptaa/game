package com.game.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record OpenInputAwardRequest(
        @NotNull Long playerId,
        @NotNull @Min(0) Long pointsAwarded
) {
}
