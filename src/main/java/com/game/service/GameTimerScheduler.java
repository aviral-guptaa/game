package com.game.service;

import com.game.domain.Game;
import com.game.domain.enums.GameStatus;
import com.game.domain.enums.QuestionPhase;
import com.game.repository.GameRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class GameTimerScheduler {

    private final GameRepository gameRepository;
    private final GameStateService gameStateService;
    private final GameService gameService;

    public GameTimerScheduler(GameRepository gameRepository, GameStateService gameStateService, GameService gameService) {
        this.gameRepository = gameRepository;
        this.gameStateService = gameStateService;
        this.gameService = gameService;
    }

    @Scheduled(fixedDelayString = "${quiz.timers.tick-ms}")
    public void advanceExpiredTimers() {
        for (Game game : gameRepository.findAll()) {
            if (game.getStatus() == GameStatus.ENDED) {
                continue;
            }
            GameStateService.ActiveGameState state = gameStateService.get(game.getId());
            if (state == null || state.currentPhase() != QuestionPhase.ACCEPTING || state.timerEndTime() == null) {
                continue;
            }
            if (!state.timerEndTime().isAfter(Instant.now())) {
                gameService.moveToPhase(game, gameService.getCurrentQuestion(game.getId(), state.currentQuestionId()), QuestionPhase.CLOSED);
            }
        }
    }
}
