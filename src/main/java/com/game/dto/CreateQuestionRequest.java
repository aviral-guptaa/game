package com.game.dto;

import com.game.domain.enums.AudioPlaybackMode;
import com.game.domain.enums.QuestionType;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateQuestionRequest(
        @NotNull Integer roundNumber,
        @NotNull QuestionType type,
        @NotBlank String text,
        String optionsJson,
        String correctAnswerJson,
        @Min(0) Integer basePoints,
        @NotNull Double decayFactor,
        @Min(0) Integer minPoints,
        @Min(0) Integer streakBonus,
        Integer penalty,
        @NotNull @Min(1) Integer timeLimitSeconds,
        String blurTimeBandsJson,
        String difficultyTag,
        boolean allowMultipleCorrect,
        boolean rapidFireEnabled,
        AudioPlaybackMode audioPlaybackMode
) {
}
