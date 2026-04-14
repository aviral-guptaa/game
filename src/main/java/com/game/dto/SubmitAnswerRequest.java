package com.game.dto;

import jakarta.validation.constraints.NotNull;

public record SubmitAnswerRequest(
        @NotNull Long playerId,
        String answerText,
        String selectedOptionsJson,
        @NotNull Long timeTakenMs
) {
}
