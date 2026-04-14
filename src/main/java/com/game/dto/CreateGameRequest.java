package com.game.dto;

import com.game.domain.enums.GameMode;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateGameRequest(
        @NotBlank String title,
        @NotNull GameMode mode,
        @Min(1) @Max(10000) Integer playerLimit,
        String joinCode
) {
}
