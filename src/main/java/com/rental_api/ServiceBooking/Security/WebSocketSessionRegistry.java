package com.rental_api.ServiceBooking.Security;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionConnectedEvent;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

import java.security.Principal;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Component
public class WebSocketSessionRegistry {

    private final Instant startedAt = Instant.now();
    private final Map<String, Set<String>> userSessions = new ConcurrentHashMap<>();
    private final Map<String, String> sessionToUser = new ConcurrentHashMap<>();

    @EventListener
    public void handleSessionConnected(SessionConnectedEvent event) {
        StompHeaderAccessor accessor = StompHeaderAccessor.wrap(event.getMessage());
        Principal user = accessor.getUser();
        String sessionId = accessor.getSessionId();

        if (user != null && sessionId != null) {
            String username = user.getName();
            sessionToUser.put(sessionId, username);
            userSessions.computeIfAbsent(username, k -> ConcurrentHashMap.newKeySet()).add(sessionId);
            log.info("WebSocket connected: user={}, sessionId={}, activeConnections={}",
                    username, sessionId, getActiveConnectionCount());
        }
    }

    @EventListener
    public void handleSessionDisconnect(SessionDisconnectEvent event) {
        String sessionId = event.getSessionId();
        if (sessionId == null) {
            return;
        }
        String username = sessionToUser.remove(sessionId);
        if (username != null) {
            Set<String> sessions = userSessions.get(username);
            if (sessions != null) {
                sessions.remove(sessionId);
                if (sessions.isEmpty()) {
                    userSessions.remove(username);
                }
            }
            log.info("WebSocket disconnected: user={}, sessionId={}, activeConnections={}",
                    username, sessionId, getActiveConnectionCount());
        }
    }

    public boolean isUserOnline(String email) {
        if (email == null) {
            return false;
        }
        Set<String> sessions = userSessions.get(email);
        return sessions != null && !sessions.isEmpty();
    }

    public int getOnlineUserCount() {
        return userSessions.size();
    }

    public int getActiveConnectionCount() {
        return sessionToUser.size();
    }

    public long getUptimeSeconds() {
        return Duration.between(startedAt, Instant.now()).getSeconds();
    }
}
