package com.rental_api.ServiceBooking.Security;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Component
@RequiredArgsConstructor
public class WebSocketAuthChannelInterceptor implements ChannelInterceptor {

    private final JwtUtils jwtUtils;

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        StompHeaderAccessor accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);

        if (accessor != null && StompCommand.CONNECT.equals(accessor.getCommand())) {
            String token = extractToken(accessor);

            if (token != null && jwtUtils.validateToken(token)) {
                Long userId = jwtUtils.extractUserId(token);
                String email = jwtUtils.extractEmail(token);
                List<String> roles = jwtUtils.extractRoles(token);

                List<SimpleGrantedAuthority> authorities = roles == null
                        ? Collections.emptyList()
                        : roles.stream()
                        .map(role -> new SimpleGrantedAuthority("ROLE_" + role))
                        .collect(Collectors.toList());

                CustomUserDetails userDetails = new CustomUserDetails(userId, email, "", authorities);
                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(userDetails, null, authorities);

                accessor.setUser(authentication);
                log.debug("WebSocket STOMP authenticated user: {} (id={})", email, userId);
            } else {
                log.warn("WebSocket STOMP CONNECT rejected: missing or invalid JWT");
                throw new IllegalArgumentException("Invalid or missing JWT token for WebSocket connection");
            }
        }

        return message;
    }

    private String extractToken(StompHeaderAccessor accessor) {
        String authHeader = accessor.getFirstNativeHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            return authHeader.substring(7);
        }
        String rawToken = accessor.getFirstNativeHeader("token");
        if (rawToken != null && !rawToken.isBlank()) {
            return rawToken.startsWith("Bearer ") ? rawToken.substring(7) : rawToken;
        }
        return null;
    }
}
