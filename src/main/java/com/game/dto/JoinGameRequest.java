package com.game.dto;

import jakarta.validation.constraints.NotBlank;

public record JoinGameRequest(
        @NotBlank String joinCode,
        @NotBlank String displayName
) {
}
