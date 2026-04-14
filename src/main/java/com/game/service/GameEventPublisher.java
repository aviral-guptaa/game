package com.game.service;

import com.game.dto.GameEventDto;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Service
public class GameEventPublisher {

    private final SimpMessagingTemplate messagingTemplate;

    public GameEventPublisher(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    public void publishToGame(Long gameId, String type, Object payload) {
        messagingTemplate.convertAndSend("/topic/game/" + gameId, new GameEventDto(type, payload));
    }

    public void publishToPlayer(Long playerId, String type, Object payload) {
        messagingTemplate.convertAndSend("/queue/player/" + playerId, new GameEventDto(type, payload));
    }
}
