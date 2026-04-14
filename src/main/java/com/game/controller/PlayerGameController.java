package com.game.controller;

import com.game.dto.ApiMessageResponse;
import com.game.dto.JoinGameRequest;
import com.game.dto.JoinGameResponse;
import com.game.dto.PlayerStatusDto;
import com.game.dto.RejoinRequest;
import com.game.dto.SubmitAnswerRequest;
import com.game.service.AnswerService;
import com.game.service.PlayerService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/games")
public class PlayerGameController {

    private final PlayerService playerService;
    private final AnswerService answerService;

    public PlayerGameController(PlayerService playerService, AnswerService answerService) {
        this.playerService = playerService;
        this.answerService = answerService;
    }

    @PostMapping("/join")
    public JoinGameResponse join(@Valid @RequestBody JoinGameRequest request) {
        return playerService.joinGame(request);
    }

    @PostMapping("/rejoin")
    public JoinGameResponse rejoin(@Valid @RequestBody RejoinRequest request) {
        return playerService.rejoin(request);
    }

    @PostMapping("/{gameId}/questions/{questionId}/answer")
    public ApiMessageResponse submitAnswer(@PathVariable Long gameId,
                                           @PathVariable Long questionId,
                                           @Valid @RequestBody SubmitAnswerRequest request,
                                           @RequestHeader("X-Rejoin-Token") String rejoinToken) {
        return answerService.submitAnswer(gameId, questionId, request, rejoinToken);
    }

    @GetMapping("/{gameId}/players/{playerId}/status")
    public PlayerStatusDto status(@PathVariable Long gameId, @PathVariable Long playerId) {
        return playerService.status(gameId, playerId);
    }
}
