package com.game.dto;

import com.game.domain.enums.EliminationRuleType;
import com.game.domain.enums.LifelineType;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record ConfigureRoundRuleRequest(
        @NotNull EliminationRuleType eliminationRule,
        Integer ruleValue,
        boolean lifelinesEnabled,
        List<LifelineType> allowedLifelines
) {
}
