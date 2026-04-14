package com.game.dto;

import jakarta.validation.constraints.NotBlank;

public record RejoinRequest(@NotBlank String rejoinToken) {
}
