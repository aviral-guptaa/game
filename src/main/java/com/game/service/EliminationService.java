package com.game.service;

import com.game.domain.AnswerSubmission;
import com.game.domain.Game;
import com.game.domain.Player;
import com.game.domain.RoundRule;
import com.game.domain.enums.EliminationRuleType;
import com.game.domain.enums.GameMode;
import com.game.exception.ApiException;
import com.game.repository.AnswerSubmissionRepository;
import com.game.repository.PlayerRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class EliminationService {

    private final PlayerRepository playerRepository;
    private final AnswerSubmissionRepository answerSubmissionRepository;

    public EliminationService(PlayerRepository playerRepository, AnswerSubmissionRepository answerSubmissionRepository) {
        this.playerRepository = playerRepository;
        this.answerSubmissionRepository = answerSubmissionRepository;
    }

    @Transactional
    public EliminationResult applyRoundElimination(Game game, RoundRule roundRule) {
        if (game.getMode() != GameMode.ELIMINATION) {
            return new EliminationResult(List.of(), playerRepository.findByGame_IdAndActiveTrueOrderByScoreDescDisplayNameAsc(game.getId()).size());
        }
        if (roundRule == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Round rule is not configured");
        }
        List<Player> activePlayers = new ArrayList<>(playerRepository.findByGame_IdAndActiveTrueOrderByScoreDescDisplayNameAsc(game.getId()));
        if (activePlayers.isEmpty()) {
            return new EliminationResult(List.of(), 0);
        }

        Map<Long, Long> roundScores = new HashMap<>();
        for (Player player : activePlayers) {
            roundScores.put(player.getId(), answerSubmissionRepository.sumPointsByPlayerAndRound(player.getId(), game.getId(), game.getCurrentRound()));
        }
        Comparator<Player> byRoundThenTotal = Comparator
                .comparingLong((Player player) -> roundScores.getOrDefault(player.getId(), 0L))
                .reversed()
                .thenComparing(Player::getScore, Comparator.reverseOrder())
                .thenComparing(Player::getDisplayName);

        List<Player> survivors = switch (roundRule.getEliminationRule()) {
            case TOP_N -> takeTop(activePlayers, roundRule.getRuleValue(), byRoundThenTotal);
            case TOP_PERCENT -> takeTop(activePlayers, Math.max(1, (int) Math.ceil(activePlayers.size() * (roundRule.getRuleValue() / 100.0))), byRoundThenTotal);
            case SCORE_THRESHOLD -> activePlayers.stream()
                    .filter(player -> roundScores.getOrDefault(player.getId(), 0L) >= roundRule.getRuleValue())
                    .sorted(byRoundThenTotal)
                    .toList();
            case FIXED_DROP -> takeTop(activePlayers, Math.max(0, activePlayers.size() - roundRule.getRuleValue()), byRoundThenTotal);
            case CORRECT_ONLY -> keepCorrectOnly(activePlayers, game.getId(), game.getCurrentRound(), byRoundThenTotal);
        };

        Set<Long> survivorIds = survivors.stream().map(Player::getId).collect(Collectors.toSet());
        List<Long> eliminatedIds = new ArrayList<>();
        int nextRank = activePlayers.size();
        for (Player player : activePlayers) {
            if (!survivorIds.contains(player.getId())) {
                player.setActive(false);
                if (player.getFinalRank() == null) {
                    player.setFinalRank(nextRank--);
                }
                eliminatedIds.add(player.getId());
            }
        }
        playerRepository.saveAll(activePlayers);
        roundRule.setSurvivorsCount(survivors.size());
        return new EliminationResult(eliminatedIds, survivors.size());
    }

    @Transactional
    public void eliminatePlayer(Player player, Integer finalRank) {
        player.setActive(false);
        player.setFinalRank(finalRank);
        playerRepository.save(player);
    }

    private List<Player> takeTop(List<Player> players, Integer count, Comparator<Player> comparator) {
        int size = Math.max(0, Math.min(players.size(), count == null ? players.size() : count));
        return players.stream().sorted(comparator).limit(size).toList();
    }

    private List<Player> keepCorrectOnly(List<Player> activePlayers, Long gameId, Integer roundNumber, Comparator<Player> comparator) {
        Set<Long> correctPlayerIds = answerSubmissionRepository.findByGameAndRound(gameId, roundNumber).stream()
                .filter(AnswerSubmission::isCorrect)
                .map(answer -> answer.getPlayer().getId())
                .collect(Collectors.toSet());
        return activePlayers.stream()
                .filter(player -> correctPlayerIds.contains(player.getId()))
                .sorted(comparator)
                .toList();
    }

    public record EliminationResult(List<Long> eliminatedPlayerIds, Integer survivorsCount) {
    }
}
