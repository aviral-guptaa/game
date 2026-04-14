package com.game.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record ExtendTimerRequest(@NotNull @Min(1) Integer extraSeconds) {
}
