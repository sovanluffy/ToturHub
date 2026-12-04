package com.rental_api.ServiceBooking.Controller;

import com.rental_api.ServiceBooking.Dto.Request.ChatMessageRequest;
import com.rental_api.ServiceBooking.Dto.Response.ApiResponse;
import com.rental_api.ServiceBooking.Dto.Response.ChatContactResponse;
import com.rental_api.ServiceBooking.Dto.Response.ChatMessageResponse;
import com.rental_api.ServiceBooking.Dto.Response.ConversationSummaryResponse;
import com.rental_api.ServiceBooking.Security.CustomUserDetails;
import com.rental_api.ServiceBooking.Services.ChatService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/chat")
@RequiredArgsConstructor
@Tag(name = "Chat", description = "Real-time 1-on-1 Chat REST APIs (also available over STOMP /ws)")
public class ChatController {

    private final ChatService chatService;

    @PostMapping("/send")
    @Operation(summary = "Send a chat message (REST fallback & triggers real-time WebSocket delivery)")
    public ResponseEntity<ApiResponse<ChatMessageResponse>> sendMessage(
            @AuthenticationPrincipal CustomUserDetails currentUser,
            @Valid @RequestBody ChatMessageRequest request
    ) {
        ChatMessageResponse response = chatService.sendMessage(
                currentUser.getUserId(),
                request.getRecipientId(),
                request.getContent()
        );
        return ResponseEntity.ok(ApiResponse.success("Message sent", response));
    }

    @GetMapping("/conversations")
    @Operation(summary = "List all conversations for the current user with unread counts and online status")
    public ResponseEntity<ApiResponse<List<ConversationSummaryResponse>>> getConversations(
            @AuthenticationPrincipal CustomUserDetails currentUser
    ) {
        return ResponseEntity.ok(ApiResponse.success(chatService.getMyConversations(currentUser.getUserId())));
    }

    @GetMapping("/contacts")
    @Operation(summary = "List active users available to chat with (including online status)")
    public ResponseEntity<ApiResponse<List<ChatContactResponse>>> getContacts(
            @AuthenticationPrincipal CustomUserDetails currentUser
    ) {
        return ResponseEntity.ok(ApiResponse.success(chatService.getContacts(currentUser.getUserId())));
    }

    @GetMapping("/history/{partnerId}")
    @Operation(summary = "Get paginated chat history with a specific user")
    public ResponseEntity<ApiResponse<Page<ChatMessageResponse>>> getHistory(
            @AuthenticationPrincipal CustomUserDetails currentUser,
            @PathVariable Long partnerId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "30") int size
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                chatService.getConversationHistory(currentUser.getUserId(), partnerId, page, size)
        ));
    }

    @PatchMapping("/read/{partnerId}")
    @Operation(summary = "Mark all unread messages from a partner as read")
    public ResponseEntity<ApiResponse<Map<String, Integer>>> markAsRead(
            @AuthenticationPrincipal CustomUserDetails currentUser,
            @PathVariable Long partnerId
    ) {
        int updated = chatService.markConversationAsRead(currentUser.getUserId(), partnerId);
        return ResponseEntity.ok(ApiResponse.success("Messages marked as read", Map.of("markedCount", updated)));
    }

    @GetMapping("/unread-count")
    @Operation(summary = "Get total unread chat message count")
    public ResponseEntity<ApiResponse<Map<String, Long>>> getUnreadCount(
            @AuthenticationPrincipal CustomUserDetails currentUser
    ) {
        long count = chatService.getTotalUnreadCount(currentUser.getUserId());
        return ResponseEntity.ok(ApiResponse.success(Map.of("unreadCount", count)));
    }
}
