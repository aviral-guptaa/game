package com.game.dto;

import java.util.List;
import java.util.Map;

public record AdminStatsDto(
        ActiveGameStateDto activeState,
        List<PlayerDto> leaderboard,
        Map<String, Long> distribution
) {
}
