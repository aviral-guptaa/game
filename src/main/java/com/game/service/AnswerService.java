package com.game.service;

import com.game.domain.AnswerSubmission;
import com.game.domain.Game;
import com.game.domain.LifelineUsage;
import com.game.domain.Player;
import com.game.domain.Question;
import com.game.domain.enums.LifelineType;
import com.game.domain.enums.QuestionPhase;
import com.game.dto.ApiMessageResponse;
import com.game.dto.OpenInputAwardRequest;
import com.game.dto.SubmitAnswerRequest;
import com.game.exception.ApiException;
import com.game.repository.AnswerSubmissionRepository;
import com.game.repository.LifelineUsageRepository;
import com.game.repository.PlayerRepository;
import com.game.repository.RoundRuleRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class AnswerService {

    private final AnswerSubmissionRepository answerSubmissionRepository;
    private final PlayerRepository playerRepository;
    private final LifelineUsageRepository lifelineUsageRepository;
    private final RoundRuleRepository roundRuleRepository;
    private final GameService gameService;
    private final GameStateService gameStateService;
    private final ScoringService scoringService;
    private final GameEventPublisher eventPublisher;
    private final Map<Long, Integer> streakByPlayer = new ConcurrentHashMap<>();

    public AnswerService(AnswerSubmissionRepository answerSubmissionRepository,
                         PlayerRepository playerRepository,
                         LifelineUsageRepository lifelineUsageRepository,
                         RoundRuleRepository roundRuleRepository,
                         GameService gameService,
                         GameStateService gameStateService,
                         ScoringService scoringService,
                         GameEventPublisher eventPublisher) {
        this.answerSubmissionRepository = answerSubmissionRepository;
        this.playerRepository = playerRepository;
        this.lifelineUsageRepository = lifelineUsageRepository;
        this.roundRuleRepository = roundRuleRepository;
        this.gameService = gameService;
        this.gameStateService = gameStateService;
        this.scoringService = scoringService;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public ApiMessageResponse submitAnswer(Long gameId, Long questionId, SubmitAnswerRequest request, String rejoinToken) {
        Player player = gameService.getPlayer(gameId, request.playerId());
        if (!player.getRejoinToken().equals(rejoinToken)) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Invalid rejoin token");
        }
        if (!player.isActive()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Eliminated players cannot answer");
        }
        GameStateService.ActiveGameState state = gameStateService.get(gameId);
        if (state == null || state.currentPhase() != QuestionPhase.ACCEPTING || !questionId.equals(state.currentQuestionId())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Question is not accepting answers");
        }
        if (!gameStateService.markAnswered(gameId, questionId, player.getId()) || answerSubmissionRepository.existsByPlayer_IdAndQuestion_Id(player.getId(), questionId)) {
            throw new ApiException(HttpStatus.CONFLICT, "Answer already submitted");
        }

        Question question = gameService.getCurrentQuestion(gameId, questionId);
        int currentStreak = streakByPlayer.getOrDefault(player.getId(), 0);
        ScoringService.ScoreResult scoreResult = scoringService.evaluate(
                question,
                player,
                request.answerText(),
                request.selectedOptionsJson(),
                request.timeTakenMs(),
                currentStreak
        );

        AnswerSubmission submission = new AnswerSubmission();
        submission.setPlayer(player);
        submission.setQuestion(question);
        submission.setAnswerText(request.answerText());
        submission.setSelectedOptionsJson(request.selectedOptionsJson());
        submission.setTimeTakenMs(request.timeTakenMs());
        submission.setCorrect(scoreResult.correct());
        submission.setPointsAwarded(scoreResult.pointsAwarded());
        answerSubmissionRepository.save(submission);

        player.setScore(player.getScore() + scoreResult.pointsAwarded());
        playerRepository.save(player);
        streakByPlayer.put(player.getId(), scoringService.calculateNewStreak(scoreResult.correct(), currentStreak));

        updateDistribution(state, request);
        publishAnswerUpdate(gameId);
        long roundScore = answerSubmissionRepository.sumPointsByPlayerAndRound(player.getId(), gameId, question.getRoundNumber());
        eventPublisher.publishToPlayer(player.getId(), "QUESTION_RESULTS", Map.of(
                "playerId", player.getId(),
                "pointsEarned", scoreResult.pointsAwarded(),
                "runningTotal", player.getScore(),
                "roundScore", roundScore,
                "isCorrect", scoreResult.correct(),
                "timeTakenMs", request.timeTakenMs()
        ));
        return new ApiMessageResponse("Answer submitted");
    }

    @Transactional
    public ApiMessageResponse awardOpenInput(Long gameId, OpenInputAwardRequest request, String adminToken) {
        Game game = gameService.getAuthorizedGame(gameId, adminToken);
        Player player = gameService.getPlayer(gameId, request.playerId());
        player.setScore(scoringService.applyManualAward(player, player.getScore(), request.pointsAwarded()));
        playerRepository.save(player);
        eventPublisher.publishToPlayer(player.getId(), "QUESTION_RESULTS", Map.of(
                "playerId", player.getId(),
                "pointsEarned", request.pointsAwarded(),
                "runningTotal", player.getScore()
        ));
        eventPublisher.publishToGame(game.getId(), "QUESTION_RESULTS", Map.of(
                "questionId", gameStateService.get(gameId) == null ? null : gameStateService.get(gameId).currentQuestionId(),
                "top5Leaderboard", gameService.leaderboard(gameId).stream().limit(5).toList()
        ));
        return new ApiMessageResponse("Open input points awarded");
    }

    @Transactional
    public ApiMessageResponse useLifeline(Long gameId, Long playerId, LifelineType lifelineType, String rejoinToken) {
        Player player = gameService.getPlayer(gameId, playerId);
        if (!player.getRejoinToken().equals(rejoinToken)) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Invalid rejoin token");
        }
        roundRuleRepository.findByGame_IdAndRoundNumber(gameId, player.getGame().getCurrentRound())
                .filter(rule -> rule.isLifelinesEnabled() && rule.getAllowedLifelines().contains(lifelineType.name()))
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "Lifeline is not available for this round"));
        if (lifelineUsageRepository.existsByPlayer_IdAndGame_IdAndLifelineType(playerId, gameId, lifelineType)) {
            throw new ApiException(HttpStatus.CONFLICT, "Lifeline already used");
        }
        LifelineUsage usage = new LifelineUsage();
        usage.setPlayer(player);
        usage.setGame(player.getGame());
        usage.setLifelineType(lifelineType);
        lifelineUsageRepository.save(usage);
        eventPublisher.publishToGame(gameId, "LIFELINE_USED", Map.of(
                "playerId", playerId,
                "gameId", gameId,
                "lifelineType", lifelineType
        ));
        return new ApiMessageResponse("Lifeline used");
    }

    private void updateDistribution(GameStateService.ActiveGameState state, SubmitAnswerRequest request) {
        String key = request.selectedOptionsJson() != null && !request.selectedOptionsJson().isBlank()
                ? request.selectedOptionsJson()
                : request.answerText() == null ? "BLANK" : request.answerText().trim();
        state.answerDistribution().merge(key, 1L, Long::sum);
    }

    private void publishAnswerUpdate(Long gameId) {
        var state = gameStateService.toDto(gameId, playerRepository.countByGame_Id(gameId));
        Map<String, Object> payload = new HashMap<>();
        payload.put("answeredCount", state.answeredCount());
        payload.put("distribution", state.answerDistribution());
        payload.put("remainingTimeMs", state.remainingTimeMs());
        payload.put("leaderboard", gameService.leaderboard(gameId).stream().limit(5).toList());
        eventPublisher.publishToGame(gameId, "ANSWER_UPDATE", payload);
    }
}
