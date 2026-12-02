package com.rental_api.ServiceBooking.Controller;

import com.rental_api.ServiceBooking.Dto.Request.ChatMessageRequest;
import com.rental_api.ServiceBooking.Dto.Request.TypingEventRequest;
import com.rental_api.ServiceBooking.Security.CustomUserDetails;
import com.rental_api.ServiceBooking.Services.ChatService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Controller;

import java.security.Principal;
import java.util.Map;

@Slf4j
@Controller
@RequiredArgsConstructor
public class WebSocketChatController {

    private final ChatService chatService;

    @MessageMapping("/chat.send")
    public void sendMessage(@Payload ChatMessageRequest request, Principal principal) {
        Long senderId = extractUserId(principal);
        if (senderId == null) {
            return;
        }
        chatService.sendMessage(senderId, request.getRecipientId(), request.getContent());
    }

    @MessageMapping("/chat.typing")
    public void typing(@Payload TypingEventRequest request, Principal principal) {
        Long senderId = extractUserId(principal);
        if (senderId == null || request.getRecipientId() == null) {
            return;
        }
        chatService.sendTypingEvent(senderId, request.getRecipientId(), request.isTyping());
    }

    @MessageMapping("/chat.read")
    public void markRead(@Payload Map<String, Long> payload, Principal principal) {
        Long currentUserId = extractUserId(principal);
        Long partnerId = payload != null ? payload.get("partnerId") : null;
        if (currentUserId == null || partnerId == null) {
            return;
        }
        chatService.markConversationAsRead(currentUserId, partnerId);
    }

    private Long extractUserId(Principal principal) {
        if (principal instanceof UsernamePasswordAuthenticationToken auth
                && auth.getPrincipal() instanceof CustomUserDetails userDetails) {
            return userDetails.getUserId();
        }
        log.warn("WebSocket message received without authenticated CustomUserDetails principal");
        return null;
    }
}
