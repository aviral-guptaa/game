package com.game.service;

import com.game.domain.Game;
import com.game.domain.Player;
import com.game.domain.Question;
import com.game.dto.GameSummaryDto;
import com.game.dto.PlayerDto;
import com.game.dto.PlayerStatusDto;
import com.game.dto.QuestionDto;
import org.springframework.stereotype.Component;

@Component
public class DtoMapper {

    public GameSummaryDto toGameSummary(Game game) {
        return new GameSummaryDto(
                game.getId(),
                game.getTitle(),
                game.getMode(),
                game.getJoinCode(),
                game.getPlayerLimit(),
                game.getStatus(),
                game.getCurrentRound(),
                game.getCreatedAt()
        );
    }

    public PlayerDto toPlayerDto(Player player) {
        return new PlayerDto(
                player.getId(),
                player.getDisplayName(),
                player.getScore(),
                player.isActive(),
                player.getFinalRank()
        );
    }

    public PlayerStatusDto toPlayerStatus(Player player) {
        return new PlayerStatusDto(
                player.getId(),
                player.getGame().getId(),
                player.getScore(),
                player.isActive(),
                player.getFinalRank()
        );
    }

    public QuestionDto toQuestionDto(Question question) {
        return new QuestionDto(
                question.getId(),
                question.getRoundNumber(),
                question.getType(),
                question.getText(),
                question.getMediaUrl(),
                question.getOptionsJson(),
                question.getBasePoints(),
                question.getDecayFactor(),
                question.getMinPoints(),
                question.getStreakBonus(),
                question.getPenalty(),
                question.getTimeLimitSeconds(),
                question.getBlurTimeBandsJson(),
                question.getDifficultyTag(),
                question.isAllowMultipleCorrect(),
                question.isRapidFireEnabled(),
                question.getAudioPlaybackMode()
        );
    }
}
