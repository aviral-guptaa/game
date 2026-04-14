package com.game.websocket;

import com.game.dto.ApiMessageResponse;
import com.game.dto.RejoinRequest;
import com.game.dto.SubmitAnswerRequest;
import com.game.dto.WebSocketAnswerMessage;
import com.game.dto.WebSocketLifelineMessage;
import com.game.dto.WebSocketRejoinMessage;
import com.game.exception.ApiException;
import com.game.service.AnswerService;
import com.game.service.PlayerService;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.http.HttpStatus;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.annotation.SendToUser;
import org.springframework.stereotype.Controller;

@Controller
public class GameWebSocketController {

    private final AnswerService answerService;
    private final PlayerService playerService;
    private final WebSocketSessionRegistry sessionRegistry;

    public GameWebSocketController(AnswerService answerService, PlayerService playerService, WebSocketSessionRegistry sessionRegistry) {
        this.answerService = answerService;
        this.playerService = playerService;
        this.sessionRegistry = sessionRegistry;
    }

    @MessageMapping("/answer")
    @SendToUser("/queue/ack")
    public ApiMessageResponse submitAnswer(@Payload WebSocketAnswerMessage message, @Header("simpSessionId") String sessionId) {
        validateSession(sessionId, message.playerId(), message.gameId());
        SubmitAnswerRequest request = new SubmitAnswerRequest(
                message.playerId(),
                message.answerText(),
                message.selectedOptionsJson(),
                message.timeTakenMs()
        );
        return answerService.submitAnswer(message.gameId(), message.questionId(), request, message.rejoinToken());
    }

    @MessageMapping("/lifeline")
    @SendToUser("/queue/ack")
    public ApiMessageResponse useLifeline(@Payload WebSocketLifelineMessage message, @Header("simpSessionId") String sessionId) {
        validateSession(sessionId, message.playerId(), message.gameId());
        return answerService.useLifeline(message.gameId(), message.playerId(), message.lifelineType(), message.rejoinToken());
    }

    @MessageMapping("/rejoin")
    @SendToUser("/queue/rejoin")
    public Object rejoin(@Payload WebSocketRejoinMessage message) {
        return playerService.rejoin(new RejoinRequest(message.rejoinToken()));
    }

    private void validateSession(String sessionId, Long playerId, Long gameId) {
        WebSocketSessionRegistry.SessionInfo sessionInfo = sessionRegistry.get(sessionId);
        if (sessionInfo == null || !sessionInfo.playerId().equals(playerId) || !sessionInfo.gameId().equals(gameId)) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "WebSocket session does not match player/game");
        }
    }
}
