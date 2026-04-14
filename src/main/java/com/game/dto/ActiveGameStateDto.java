package com.game.dto;

import com.game.domain.enums.QuestionPhase;

import java.time.Instant;
import java.util.Map;

public record ActiveGameStateDto(
        QuestionPhase phase,
        Instant phaseStartTime,
        Long currentQuestionId,
        Instant timerEndTime,
        long answeredCount,
        long totalPlayers,
        Map<String, Long> answerDistribution,
        Long remainingTimeMs
) {
}
