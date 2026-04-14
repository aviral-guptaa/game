package com.game.controller;

import com.game.dto.AdminStatsDto;
import com.game.dto.ApiMessageResponse;
import com.game.dto.ConfigureRoundRuleRequest;
import com.game.dto.CreateGameRequest;
import com.game.dto.CreateGameResponse;
import com.game.dto.CreateQuestionRequest;
import com.game.dto.ExtendTimerRequest;
import com.game.dto.OpenInputAwardRequest;
import com.game.dto.QuestionDto;
import com.game.service.AnswerService;
import com.game.service.DtoMapper;
import com.game.service.GameService;
import com.game.service.QuestionService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/games")
public class AdminGameController {

    private final GameService gameService;
    private final QuestionService questionService;
    private final AnswerService answerService;
    private final DtoMapper dtoMapper;

    public AdminGameController(GameService gameService, QuestionService questionService, AnswerService answerService, DtoMapper dtoMapper) {
        this.gameService = gameService;
        this.questionService = questionService;
        this.answerService = answerService;
        this.dtoMapper = dtoMapper;
    }

    @PostMapping
    @Operation(summary = "Create a new game")
    public CreateGameResponse createGame(@Valid @RequestBody CreateGameRequest request) {
        return gameService.createGame(request);
    }

    @PostMapping(value = "/{gameId}/questions", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public QuestionDto addQuestion(@PathVariable Long gameId,
                                   @RequestPart("question") @Valid CreateQuestionRequest request,
                                   @RequestPart(value = "media", required = false) MultipartFile media,
                                   @RequestHeader("X-Admin-Token") String adminToken) {
        return dtoMapper.toQuestionDto(questionService.createQuestion(gameService.getAuthorizedGame(gameId, adminToken), request, media));
    }

    @PutMapping("/{gameId}/rounds/{roundNumber}/elimination-rule")
    public ApiMessageResponse configureRule(@PathVariable Long gameId,
                                            @PathVariable Integer roundNumber,
                                            @Valid @RequestBody ConfigureRoundRuleRequest request,
                                            @RequestHeader("X-Admin-Token") String adminToken) {
        gameService.configureRoundRule(gameId, roundNumber, request, adminToken);
        return new ApiMessageResponse("Round rule configured");
    }

    @PostMapping("/{gameId}/start")
    public ApiMessageResponse start(@PathVariable Long gameId, @RequestHeader("X-Admin-Token") String adminToken) {
        return gameService.startGame(gameId, adminToken);
    }

    @PostMapping("/{gameId}/next-phase")
    public ApiMessageResponse nextPhase(@PathVariable Long gameId, @RequestHeader("X-Admin-Token") String adminToken) {
        return gameService.nextPhase(gameId, adminToken);
    }

    @PostMapping("/{gameId}/pause")
    public ApiMessageResponse pause(@PathVariable Long gameId, @RequestHeader("X-Admin-Token") String adminToken) {
        return gameService.pauseGame(gameId, adminToken);
    }

    @PostMapping("/{gameId}/skip")
    public ApiMessageResponse skip(@PathVariable Long gameId, @RequestHeader("X-Admin-Token") String adminToken) {
        return gameService.skipQuestion(gameId, adminToken);
    }

    @PostMapping("/{gameId}/extend-timer")
    public ApiMessageResponse extendTimer(@PathVariable Long gameId,
                                          @Valid @RequestBody ExtendTimerRequest request,
                                          @RequestHeader("X-Admin-Token") String adminToken) {
        return gameService.extendTimer(gameId, request.extraSeconds(), adminToken);
    }

    @PostMapping("/{gameId}/reveal-answer")
    public ApiMessageResponse revealAnswer(@PathVariable Long gameId, @RequestHeader("X-Admin-Token") String adminToken) {
        return gameService.revealAnswer(gameId, adminToken);
    }

    @PostMapping("/{gameId}/eliminate/{playerId}")
    public ApiMessageResponse eliminate(@PathVariable Long gameId,
                                        @PathVariable Long playerId,
                                        @RequestHeader("X-Admin-Token") String adminToken) {
        return gameService.manualEliminate(gameId, playerId, adminToken);
    }

    @PostMapping("/{gameId}/end")
    public ApiMessageResponse end(@PathVariable Long gameId, @RequestHeader("X-Admin-Token") String adminToken) {
        return gameService.endGame(gameId, adminToken);
    }

    @GetMapping("/{gameId}/admin/stats")
    public AdminStatsDto stats(@PathVariable Long gameId, @RequestHeader("X-Admin-Token") String adminToken) {
        return gameService.adminStats(gameId, adminToken);
    }

    @PostMapping("/{gameId}/open-input-award")
    public ApiMessageResponse awardOpenInput(@PathVariable Long gameId,
                                             @Valid @RequestBody OpenInputAwardRequest request,
                                             @RequestHeader("X-Admin-Token") String adminToken) {
        return answerService.awardOpenInput(gameId, request, adminToken);
    }
}
