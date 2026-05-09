package com.kpi.web_lab2.websocket;

import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketSession;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Collection;

@Component
public class UserSessionStore {
    private final Map<String, UserSession> sessions = new ConcurrentHashMap<>();

    public void addSession(WebSocketSession session) {
        sessions.put(session.getId(), new UserSession(session));
    }

    public void removeSession(String sessionId) {
        sessions.remove(sessionId);
    }

    public UserSession getSession(String sessionId) {
        return sessions.get(sessionId);
    }

    public Collection<UserSession> getAllSessions() {
        return sessions.values();
    }
}
