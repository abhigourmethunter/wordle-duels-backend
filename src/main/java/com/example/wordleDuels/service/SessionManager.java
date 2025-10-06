package com.example.wordleDuels.service;

import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Component;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

import com.example.wordleDuels.entity.GameMessage;
import com.example.wordleDuels.entity.Player;
import com.fasterxml.jackson.databind.ObjectMapper;

@Component
public class SessionManager {
	private final ObjectMapper objectMapper = new ObjectMapper();
	
    private final Map<String, WebSocketSession> sessions;
    private final Map<String, String> sessionToPlayer;
    private final Map<String, String> playerToSession;

    public SessionManager() {
        this.sessions = new ConcurrentHashMap<>();
        this.sessionToPlayer = new ConcurrentHashMap<>();
        this.playerToSession = new ConcurrentHashMap<>();
    }

    public void addSession(WebSocketSession session) {
        sessions.put(session.getId(), session);
    }
    
    public boolean isSessionAPlayer(String sessionId) {
    	return sessionToPlayer.containsKey(sessionId);
    }

    public void removeSession(String sessionId) {
        String playerId = sessionToPlayer.remove(sessionId);
        if (playerId != null) {
            playerToSession.remove(playerId);
        }
        sessions.remove(sessionId);
    }

    public void updatePlayerSessionMaps(Player p, WebSocketSession session) {
        sessionToPlayer.put(session.getId(), p.getPlayerId());
        playerToSession.put(p.getPlayerId(), session.getId());
    }

    public WebSocketSession getSessionById(String sessionId) {
        return sessions.get(sessionId);
    }

    public String getPlayerIdBySessionId(String sessionId) {
        return sessionToPlayer.get(sessionId);
    }

    public String getSessionIdByPlayerId(String playerId) {
        return playerToSession.get(playerId);
    }

    public Optional<WebSocketSession> getSessionByPlayerId(String playerId) {
        String sessionId = playerToSession.get(playerId);
        return Optional.ofNullable(sessions.get(sessionId));
    }

    public boolean isPlayerOnline(String playerId) {
        return playerToSession.containsKey(playerId) && sessions.containsKey(playerToSession.get(playerId));
    }

    public Collection<WebSocketSession> getAllSessions() {
        return sessions.values();
    }

    public Collection<String> getAllOnlinePlayerIds() {
        return playerToSession.keySet();
    }

    public boolean sendMessageToPlayer(String playerId, GameMessage message) {
        Optional<WebSocketSession> sessionOpt = getSessionByPlayerId(playerId);
        if (sessionOpt.isPresent() && sessionOpt.get().isOpen()) {
            try {
                sessionOpt.get().sendMessage(new TextMessage(objectMapper.writeValueAsString(message)));
                return true;
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return false;
    }
    
    public void removeSessionAndPlayerByPlayerId(String playerId) {
    	String sessionId = playerToSession.get(playerId);
    	sessions.remove(sessionId);
    	sessionToPlayer.remove(sessionId);
    	playerToSession.remove(playerId);
    }

    public void broadcast(String message) {
        for (WebSocketSession session : sessions.values()) {
            if (session.isOpen()) {
                try {
                    session.sendMessage(new org.springframework.web.socket.TextMessage(message));
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }
    }
}
