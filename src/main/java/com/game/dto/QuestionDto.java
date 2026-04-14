package com.game.dto;

import com.game.domain.enums.AudioPlaybackMode;
import com.game.domain.enums.QuestionType;

public record QuestionDto(
        Long questionId,
        Integer roundNumber,
        QuestionType type,
        String text,
        String mediaUrl,
        String optionsJson,
        Integer basePoints,
        Double decayFactor,
        Integer minPoints,
        Integer streakBonus,
        Integer penalty,
        Integer timeLimitSeconds,
        String blurTimeBandsJson,
        String difficultyTag,
        boolean allowMultipleCorrect,
        boolean rapidFireEnabled,
        AudioPlaybackMode audioPlaybackMode
) {
}
