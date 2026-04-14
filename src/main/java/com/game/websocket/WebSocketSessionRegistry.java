package com.game.websocket;

import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class WebSocketSessionRegistry {

    private final Map<String, SessionInfo> sessions = new ConcurrentHashMap<>();

    public void register(String sessionId, Long playerId, Long gameId) {
        sessions.put(sessionId, new SessionInfo(playerId, gameId));
    }

    public void remove(String sessionId) {
        sessions.remove(sessionId);
    }

    public SessionInfo get(String sessionId) {
        return sessions.get(sessionId);
    }

    public record SessionInfo(Long playerId, Long gameId) {
    }
}
