package com.rental_api.ServiceBooking.Controller;

import com.rental_api.ServiceBooking.Dto.Response.ApiResponse;
import com.rental_api.ServiceBooking.Dto.Response.NotificationResponse;
import com.rental_api.ServiceBooking.Security.CustomUserDetails;
import com.rental_api.ServiceBooking.Security.WebSocketSessionRegistry;
import com.rental_api.ServiceBooking.Services.NotificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequiredArgsConstructor
@Tag(name = "Notifications & WebSocket", description = "Real-time notifications and WebSocket health endpoints")
public class NotificationController {

    private final NotificationService notificationService;
    private final WebSocketSessionRegistry sessionRegistry;

    @GetMapping("/api/v1/notifications")
    @Operation(summary = "Get paginated notifications for the current user")
    public ResponseEntity<ApiResponse<Page<NotificationResponse>>> getMyNotifications(
            @AuthenticationPrincipal CustomUserDetails currentUser,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                notificationService.getMyNotifications(currentUser.getUserId(), page, size)
        ));
    }

    @GetMapping("/api/v1/notifications/unread-count")
    @Operation(summary = "Get unread notification count for the current user")
    public ResponseEntity<ApiResponse<Map<String, Long>>> getUnreadCount(
            @AuthenticationPrincipal CustomUserDetails currentUser
    ) {
        long count = notificationService.getUnreadCount(currentUser.getUserId());
        return ResponseEntity.ok(ApiResponse.success(Map.of("unreadCount", count)));
    }

    @PatchMapping("/api/v1/notifications/{id}/read")
    @Operation(summary = "Mark a single notification as read")
    public ResponseEntity<ApiResponse<NotificationResponse>> markAsRead(
            @AuthenticationPrincipal CustomUserDetails currentUser,
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                "Notification marked as read",
                notificationService.markAsRead(id, currentUser.getUserId())
        ));
    }

    @PatchMapping("/api/v1/notifications/read-all")
    @Operation(summary = "Mark all notifications as read for the current user")
    public ResponseEntity<ApiResponse<Map<String, Integer>>> markAllAsRead(
            @AuthenticationPrincipal CustomUserDetails currentUser
    ) {
        int updated = notificationService.markAllAsRead(currentUser.getUserId());
        return ResponseEntity.ok(ApiResponse.success("All notifications marked as read", Map.of("markedCount", updated)));
    }

    @GetMapping("/api/v1/ws/health")
    @Operation(summary = "WebSocket server health check (uptime, active connections, online users)")
    public ResponseEntity<ApiResponse<Map<String, Object>>> wsHealth() {
        return ResponseEntity.ok(ApiResponse.success(Map.of(
                "status", "UP",
                "endpoint", "/ws",
                "sockJsEndpoint", "/ws-sockjs",
                "uptimeSeconds", sessionRegistry.getUptimeSeconds(),
                "activeConnections", sessionRegistry.getActiveConnectionCount(),
                "onlineUsers", sessionRegistry.getOnlineUserCount()
        )));
    }
}
