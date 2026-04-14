package com.game.dto;

public record WebSocketAnswerMessage(
        Long gameId,
        Long playerId,
        Long questionId,
        String answerText,
        String selectedOptionsJson,
        Long timeTakenMs,
        String rejoinToken
) {
}
