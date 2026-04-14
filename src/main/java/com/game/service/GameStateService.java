package com.game.service;

import com.game.domain.enums.QuestionPhase;
import com.game.dto.ActiveGameStateDto;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Service
public class GameStateService {

    private final ConcurrentMap<Long, ActiveGameState> activeGames = new ConcurrentHashMap<>();
    private final ConcurrentMap<String, Set<Long>> answerTracking = new ConcurrentHashMap<>();

    public ActiveGameState getOrCreate(Long gameId) {
        return activeGames.computeIfAbsent(gameId, ignored -> new ActiveGameState());
    }

    public ActiveGameState get(Long gameId) {
        return activeGames.get(gameId);
    }

    public void remove(Long gameId) {
        activeGames.remove(gameId);
        answerTracking.keySet().removeIf(key -> key.startsWith(gameId + ":"));
    }

    public boolean markAnswered(Long gameId, Long questionId, Long playerId) {
        String key = gameId + ":" + questionId;
        Set<Long> players = answerTracking.computeIfAbsent(key, ignored -> ConcurrentHashMap.newKeySet());
        boolean added = players.add(playerId);
        if (added) {
            getOrCreate(gameId).answeredPlayerIds().add(playerId);
        }
        return added;
    }

    public void resetForQuestion(Long gameId, Long questionId) {
        ActiveGameState state = getOrCreate(gameId);
        state.setCurrentQuestionId(questionId);
        state.answeredPlayerIds().clear();
        state.answerDistribution().clear();
        state.setPausedRemainingMs(null);
        answerTracking.put(gameId + ":" + questionId, ConcurrentHashMap.newKeySet());
    }

    public ActiveGameStateDto toDto(Long gameId, long totalPlayers) {
        ActiveGameState state = activeGames.get(gameId);
        if (state == null) {
            return new ActiveGameStateDto(QuestionPhase.REVEAL, null, null, null, 0, totalPlayers, Map.of(), null);
        }
        Long remaining;
        if (state.currentPhase() == QuestionPhase.PAUSED) {
            remaining = state.pausedRemainingMs();
        } else {
            remaining = state.timerEndTime() == null ? null : Math.max(0, state.timerEndTime().toEpochMilli() - Instant.now().toEpochMilli());
        }
        return new ActiveGameStateDto(
                state.currentPhase(),
                state.phaseStartTime(),
                state.currentQuestionId(),
                state.timerEndTime(),
                state.answeredPlayerIds().size(),
                totalPlayers,
                Map.copyOf(state.answerDistribution()),
                remaining
        );
    }

    public static final class ActiveGameState {
        private volatile QuestionPhase currentPhase = QuestionPhase.REVEAL;
        private volatile Instant phaseStartTime;
        private volatile Long currentQuestionId;
        private final Set<Long> answeredPlayerIds = ConcurrentHashMap.newKeySet();
        private final ConcurrentMap<String, Long> answerDistribution = new ConcurrentHashMap<>();
        private volatile Instant timerEndTime;
        private volatile Long pausedRemainingMs;

        public QuestionPhase currentPhase() {
            return currentPhase;
        }

        public void setCurrentPhase(QuestionPhase currentPhase) {
            this.currentPhase = currentPhase;
            this.phaseStartTime = Instant.now();
        }

        public Instant phaseStartTime() {
            return phaseStartTime;
        }

        public Long currentQuestionId() {
            return currentQuestionId;
        }

        public void setCurrentQuestionId(Long currentQuestionId) {
            this.currentQuestionId = currentQuestionId;
        }

        public Set<Long> answeredPlayerIds() {
            return answeredPlayerIds;
        }

        public ConcurrentMap<String, Long> answerDistribution() {
            return answerDistribution;
        }

        public Instant timerEndTime() {
            return timerEndTime;
        }

        public void setTimerEndTime(Instant timerEndTime) {
            this.timerEndTime = timerEndTime;
        }

        public Long pausedRemainingMs() {
            return pausedRemainingMs;
        }

        public void setPausedRemainingMs(Long pausedRemainingMs) {
            this.pausedRemainingMs = pausedRemainingMs;
        }
    }
}
