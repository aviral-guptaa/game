package com.game.service;

import com.game.domain.Game;
import com.game.domain.Player;
import com.game.domain.Question;
import com.game.domain.RoundRule;
import com.game.domain.enums.GameStatus;
import com.game.domain.enums.QuestionPhase;
import com.game.dto.ActiveGameStateDto;
import com.game.dto.AdminStatsDto;
import com.game.dto.ApiMessageResponse;
import com.game.dto.ConfigureRoundRuleRequest;
import com.game.dto.CreateGameRequest;
import com.game.dto.CreateGameResponse;
import com.game.dto.PlayerDto;
import com.game.dto.QuestionDto;
import com.game.dto.SpectatorViewDto;
import com.game.exception.ApiException;
import com.game.repository.GameRepository;
import com.game.repository.PlayerRepository;
import com.game.repository.QuestionRepository;
import com.game.repository.RoundRuleRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

@Service
public class GameService {

    private final GameRepository gameRepository;
    private final PlayerRepository playerRepository;
    private final QuestionRepository questionRepository;
    private final RoundRuleRepository roundRuleRepository;
    private final DtoMapper dtoMapper;
    private final GameStateService gameStateService;
    private final GameEventPublisher eventPublisher;
    private final EliminationService eliminationService;

    public GameService(GameRepository gameRepository,
                       PlayerRepository playerRepository,
                       QuestionRepository questionRepository,
                       RoundRuleRepository roundRuleRepository,
                       DtoMapper dtoMapper,
                       GameStateService gameStateService,
                       GameEventPublisher eventPublisher,
                       EliminationService eliminationService) {
        this.gameRepository = gameRepository;
        this.playerRepository = playerRepository;
        this.questionRepository = questionRepository;
        this.roundRuleRepository = roundRuleRepository;
        this.dtoMapper = dtoMapper;
        this.gameStateService = gameStateService;
        this.eventPublisher = eventPublisher;
        this.eliminationService = eliminationService;
    }

    @Transactional
    public CreateGameResponse createGame(CreateGameRequest request) {
        String joinCode = normalizeJoinCode(request.joinCode());
        if (gameRepository.existsByJoinCode(joinCode)) {
            throw new ApiException(HttpStatus.CONFLICT, "Join code already exists");
        }
        Game game = new Game();
        game.setTitle(request.title().trim());
        game.setMode(request.mode());
        game.setPlayerLimit(request.playerLimit());
        game.setJoinCode(joinCode);
        game.setStatus(GameStatus.LOBBY);
        game.setCurrentRound(1);
        game.setAdminToken(UUID.randomUUID().toString());
        Game saved = gameRepository.save(game);
        return new CreateGameResponse(saved.getId(), saved.getJoinCode(), saved.getAdminToken(), dtoMapper.toGameSummary(saved));
    }

    @Transactional
    public RoundRule configureRoundRule(Long gameId, Integer roundNumber, ConfigureRoundRuleRequest request, String adminToken) {
        Game game = getAuthorizedGame(gameId, adminToken);
        RoundRule rule = roundRuleRepository.findByGame_IdAndRoundNumber(gameId, roundNumber).orElseGet(RoundRule::new);
        rule.setGame(game);
        rule.setRoundNumber(roundNumber);
        rule.setEliminationRule(request.eliminationRule());
        rule.setRuleValue(request.ruleValue());
        rule.setLifelinesEnabled(request.lifelinesEnabled());
        rule.setAllowedLifelines(request.allowedLifelines());
        return roundRuleRepository.save(rule);
    }

    @Transactional
    public ApiMessageResponse startGame(Long gameId, String adminToken) {
        Game game = getAuthorizedGame(gameId, adminToken);
        List<Question> questions = questionRepository.findByGame_IdOrderByRoundNumberAscIdAsc(gameId);
        if (questions.isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Add at least one question before starting");
        }
        Question firstQuestion = questions.get(0);
        game.setStatus(GameStatus.ACTIVE);
        game.setCurrentRound(firstQuestion.getRoundNumber());
        gameRepository.save(game);

        GameStateService.ActiveGameState state = gameStateService.getOrCreate(gameId);
        state.setCurrentPhase(QuestionPhase.REVEAL);
        state.setCurrentQuestionId(firstQuestion.getId());
        state.setTimerEndTime(null);
        gameStateService.resetForQuestion(gameId, firstQuestion.getId());

        eventPublisher.publishToGame(gameId, "GAME_STARTED", Map.of(
                "gameMode", game.getMode(),
                "totalRounds", questions.stream().map(Question::getRoundNumber).distinct().count()
        ));
        eventPublisher.publishToGame(gameId, "PHASE_CHANGE", buildPhasePayload(game, firstQuestion));
        return new ApiMessageResponse("Game started");
    }

    @Transactional
    public ApiMessageResponse nextPhase(Long gameId, String adminToken) {
        Game game = getAuthorizedGame(gameId, adminToken);
        GameStateService.ActiveGameState state = getRequiredState(gameId);
        Question currentQuestion = getCurrentQuestion(gameId, state.currentQuestionId());
        if (state.currentPhase() == QuestionPhase.PAUSED) {
            resumePausedQuestion(game, currentQuestion, state);
            return new ApiMessageResponse("Question resumed");
        }
        QuestionPhase next = switch (state.currentPhase()) {
            case REVEAL -> QuestionPhase.ACCEPTING;
            case ACCEPTING -> QuestionPhase.CLOSED;
            case CLOSED -> QuestionPhase.RESULTS;
            case RESULTS -> null;
            case PAUSED -> throw new IllegalStateException("Paused phase should resume before advancing");
        };
        if (next != null) {
            moveToPhase(game, currentQuestion, next);
            return new ApiMessageResponse("Phase advanced to " + next);
        }
        return moveToNextQuestionOrRound(game);
    }

    @Transactional
    public ApiMessageResponse pauseGame(Long gameId, String adminToken) {
        Game game = getAuthorizedGame(gameId, adminToken);
        GameStateService.ActiveGameState state = getRequiredState(gameId);
        if (state.currentPhase() != QuestionPhase.ACCEPTING) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Only accepting questions can be paused");
        }
        long remaining = state.timerEndTime() == null ? 0L : Math.max(0, state.timerEndTime().toEpochMilli() - Instant.now().toEpochMilli());
        state.setPausedRemainingMs(remaining);
        state.setTimerEndTime(null);
        state.setCurrentPhase(QuestionPhase.PAUSED);
        game.setStatus(GameStatus.PAUSED);
        gameRepository.save(game);
        eventPublisher.publishToGame(gameId, "PHASE_CHANGE", gameStateService.toDto(gameId, playerRepository.countByGame_Id(gameId)));
        return new ApiMessageResponse("Game paused");
    }

    @Transactional
    public ApiMessageResponse skipQuestion(Long gameId, String adminToken) {
        Game game = getAuthorizedGame(gameId, adminToken);
        return moveToNextQuestionOrRound(game);
    }

    @Transactional
    public ApiMessageResponse extendTimer(Long gameId, int extraSeconds, String adminToken) {
        getAuthorizedGame(gameId, adminToken);
        GameStateService.ActiveGameState state = getRequiredState(gameId);
        if (state.currentPhase() == QuestionPhase.PAUSED) {
            long baseRemaining = state.pausedRemainingMs() == null ? 0L : state.pausedRemainingMs();
            state.setPausedRemainingMs(baseRemaining + (extraSeconds * 1000L));
        } else {
            Instant base = state.timerEndTime() == null ? Instant.now() : state.timerEndTime();
            state.setTimerEndTime(base.plusSeconds(extraSeconds));
        }
        eventPublisher.publishToGame(gameId, "PHASE_CHANGE", gameStateService.toDto(gameId, playerRepository.countByGame_Id(gameId)));
        return new ApiMessageResponse("Timer extended");
    }

    @Transactional
    public ApiMessageResponse revealAnswer(Long gameId, String adminToken) {
        Game game = getAuthorizedGame(gameId, adminToken);
        GameStateService.ActiveGameState state = getRequiredState(gameId);
        Question question = getCurrentQuestion(gameId, state.currentQuestionId());
        if (state.currentPhase() == QuestionPhase.PAUSED) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Resume the question before revealing the answer");
        }
        moveToPhase(game, question, QuestionPhase.CLOSED);
        return new ApiMessageResponse("Answer revealed");
    }

    @Transactional
    public ApiMessageResponse manualEliminate(Long gameId, Long playerId, String adminToken) {
        Game game = getAuthorizedGame(gameId, adminToken);
        Player player = getPlayer(gameId, playerId);
        int finalRank = playerRepository.findByGame_IdAndActiveTrueOrderByScoreDescDisplayNameAsc(gameId).size();
        eliminationService.eliminatePlayer(player, finalRank);
        eventPublisher.publishToPlayer(playerId, "PLAYER_ELIMINATED", Map.of("playerId", playerId, "finalRank", finalRank));
        eventPublisher.publishToGame(gameId, "ROUND_END", Map.of("eliminatedPlayerIds", List.of(playerId), "survivorsCount", Math.max(0, finalRank - 1)));
        return new ApiMessageResponse("Player eliminated");
    }

    @Transactional
    public ApiMessageResponse endGame(Long gameId, String adminToken) {
        Game game = getAuthorizedGame(gameId, adminToken);
        game.setStatus(GameStatus.ENDED);
        gameRepository.save(game);
        gameStateService.remove(gameId);
        List<PlayerDto> leaderboard = leaderboard(gameId);
        Map<String, Object> payload = new HashMap<>();
        payload.put("finalLeaderboard", leaderboard);
        payload.put("winner", leaderboard.isEmpty() ? null : leaderboard.get(0));
        eventPublisher.publishToGame(gameId, "GAME_END", payload);
        return new ApiMessageResponse("Game ended");
    }

    @Transactional(readOnly = true)
    public AdminStatsDto adminStats(Long gameId, String adminToken) {
        getAuthorizedGame(gameId, adminToken);
        ActiveGameStateDto state = gameStateService.toDto(gameId, playerRepository.countByGame_Id(gameId));
        List<PlayerDto> leaderboard = leaderboard(gameId);
        return new AdminStatsDto(state, leaderboard, state.answerDistribution());
    }

    @Transactional(readOnly = true)
    public SpectatorViewDto spectatorView(Long gameId) {
        Game game = getGame(gameId);
        ActiveGameStateDto state = gameStateService.toDto(gameId, playerRepository.countByGame_Id(gameId));
        QuestionDto currentQuestion = null;
        if (state.currentQuestionId() != null) {
            currentQuestion = dtoMapper.toQuestionDto(getCurrentQuestion(gameId, state.currentQuestionId()));
        }
        return new SpectatorViewDto(
                dtoMapper.toGameSummary(game),
                state,
                currentQuestion,
                playerRepository.findByGame_Id(gameId).stream().map(dtoMapper::toPlayerDto).toList(),
                leaderboard(gameId).stream().limit(5).toList()
        );
    }

    public Game getGame(Long gameId) {
        return gameRepository.findById(gameId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Game not found"));
    }

    public Game getAuthorizedGame(Long gameId, String adminToken) {
        Game game = getGame(gameId);
        if (adminToken == null || !adminToken.equals(game.getAdminToken())) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Invalid admin token");
        }
        return game;
    }

    public Player getPlayer(Long gameId, Long playerId) {
        Player player = playerRepository.findById(playerId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Player not found"));
        if (!player.getGame().getId().equals(gameId)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Player does not belong to this game");
        }
        return player;
    }

    public Question getCurrentQuestion(Long gameId, Long questionId) {
        return questionRepository.findByGame_IdAndId(gameId, questionId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Question not found"));
    }

    public List<PlayerDto> leaderboard(Long gameId) {
        return playerRepository.findByGame_IdOrderByScoreDescDisplayNameAsc(gameId).stream()
                .map(dtoMapper::toPlayerDto)
                .toList();
    }

    public void moveToPhase(Game game, Question question, QuestionPhase phase) {
        GameStateService.ActiveGameState state = getRequiredState(game.getId());
        state.setCurrentPhase(phase);
        if (phase == QuestionPhase.ACCEPTING) {
            game.setStatus(GameStatus.ROUND_IN_PROGRESS);
            long durationMs = state.pausedRemainingMs() != null ? state.pausedRemainingMs() : question.getTimeLimitSeconds() * 1000L;
            state.setTimerEndTime(Instant.now().plusMillis(durationMs));
            state.setPausedRemainingMs(null);
        } else {
            state.setTimerEndTime(null);
            game.setStatus(phase == QuestionPhase.CLOSED || phase == QuestionPhase.RESULTS ? GameStatus.ACTIVE : game.getStatus());
        }
        gameRepository.save(game);
        eventPublisher.publishToGame(game.getId(), "PHASE_CHANGE", buildPhasePayload(game, question));
        if (phase == QuestionPhase.RESULTS) {
            publishResults(game, question);
        }
    }

    private ApiMessageResponse moveToNextQuestionOrRound(Game game) {
        List<Question> questions = questionRepository.findByGame_IdOrderByRoundNumberAscIdAsc(game.getId());
        GameStateService.ActiveGameState state = getRequiredState(game.getId());
        int currentIndex = -1;
        for (int i = 0; i < questions.size(); i++) {
            if (questions.get(i).getId().equals(state.currentQuestionId())) {
                currentIndex = i;
                break;
            }
        }
        if (currentIndex < 0) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "No active question found");
        }
        Question current = questions.get(currentIndex);
        Question next = currentIndex + 1 < questions.size() ? questions.get(currentIndex + 1) : null;

        if (next == null) {
            game.setStatus(GameStatus.ENDED);
            gameRepository.save(game);
            gameStateService.remove(game.getId());
            List<PlayerDto> leaderboard = leaderboard(game.getId());
            Map<String, Object> payload = new HashMap<>();
            payload.put("finalLeaderboard", leaderboard);
            payload.put("winner", leaderboard.stream().findFirst().orElse(null));
            eventPublisher.publishToGame(game.getId(), "GAME_END", payload);
            return new ApiMessageResponse("Game completed");
        }

        if (!next.getRoundNumber().equals(current.getRoundNumber())) {
            RoundRule roundRule = roundRuleRepository.findByGame_IdAndRoundNumber(game.getId(), current.getRoundNumber()).orElse(null);
            EliminationService.EliminationResult eliminationResult = eliminationService.applyRoundElimination(game, roundRule);
            eventPublisher.publishToGame(game.getId(), "ROUND_END", Map.of(
                    "eliminatedPlayerIds", eliminationResult.eliminatedPlayerIds(),
                    "survivorsCount", eliminationResult.survivorsCount(),
                    "nextRoundNumber", next.getRoundNumber()
            ));
            game.setCurrentRound(next.getRoundNumber());
        }

        gameRepository.save(game);
        gameStateService.resetForQuestion(game.getId(), next.getId());
        moveToPhase(game, next, QuestionPhase.REVEAL);
        return new ApiMessageResponse("Moved to next question");
    }

    private void resumePausedQuestion(Game game, Question question, GameStateService.ActiveGameState state) {
        state.setCurrentPhase(QuestionPhase.ACCEPTING);
        long durationMs = state.pausedRemainingMs() == null ? question.getTimeLimitSeconds() * 1000L : state.pausedRemainingMs();
        state.setTimerEndTime(Instant.now().plusMillis(durationMs));
        state.setPausedRemainingMs(null);
        game.setStatus(GameStatus.ROUND_IN_PROGRESS);
        gameRepository.save(game);
        eventPublisher.publishToGame(game.getId(), "PHASE_CHANGE", buildPhasePayload(game, question));
    }

    private void publishResults(Game game, Question question) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("correctAnswer", question.getCorrectAnswerJson());
        payload.put("top5Leaderboard", leaderboard(game.getId()).stream().limit(5).toList());
        payload.put("questionId", question.getId());
        payload.put("questionType", question.getType());
        eventPublisher.publishToGame(game.getId(), "QUESTION_RESULTS", payload);
    }

    private GameStateService.ActiveGameState getRequiredState(Long gameId) {
        GameStateService.ActiveGameState state = gameStateService.get(gameId);
        if (state == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Game has not been started");
        }
        return state;
    }

    private Map<String, Object> buildPhasePayload(Game game, Question question) {
        ActiveGameStateDto state = gameStateService.toDto(game.getId(), playerRepository.countByGame_Id(game.getId()));
        return Map.of(
                "phase", state.phase(),
                "question", dtoMapper.toQuestionDto(question),
                "timerDuration", question.getTimeLimitSeconds(),
                "answeredCount", state.answeredCount(),
                "totalPlayers", state.totalPlayers(),
                "remainingTimeMs", state.remainingTimeMs()
        );
    }

    private String normalizeJoinCode(String requestedJoinCode) {
        if (requestedJoinCode != null && !requestedJoinCode.isBlank()) {
            return requestedJoinCode.trim().toUpperCase(Locale.ROOT);
        }
        for (int attempt = 0; attempt < 20; attempt++) {
            String generated = UUID.randomUUID().toString().substring(0, 6).toUpperCase(Locale.ROOT);
            if (!gameRepository.existsByJoinCode(generated)) {
                return generated;
            }
        }
        throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "Unable to generate unique join code");
    }
}
