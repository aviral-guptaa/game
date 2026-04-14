package com.game.dto;

import java.util.List;

public record SpectatorViewDto(
        GameSummaryDto game,
        ActiveGameStateDto activeState,
        QuestionDto currentQuestion,
        List<PlayerDto> players,
        List<PlayerDto> leaderboard
) {
}
