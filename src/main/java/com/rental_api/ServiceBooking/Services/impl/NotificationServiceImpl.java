package com.rental_api.ServiceBooking.Services.impl;

import com.rental_api.ServiceBooking.Dto.Response.NotificationResponse;
import com.rental_api.ServiceBooking.Entity.Notification;
import com.rental_api.ServiceBooking.Entity.User;
import com.rental_api.ServiceBooking.Exception.ResourceNotFoundException;
import com.rental_api.ServiceBooking.Exception.UnauthorizedException;
import com.rental_api.ServiceBooking.Repository.NotificationRepository;
import com.rental_api.ServiceBooking.Services.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notificationRepository;
    private final SimpMessagingTemplate messagingTemplate;

    @Override
    @Transactional
    public NotificationResponse notifyUser(User recipient, String type, String title, String message, String referenceId) {
        Notification notification = Notification.builder()
                .recipient(recipient)
                .targetRole("USER")
                .type(type)
                .title(title)
                .message(message)
                .referenceId(referenceId)
                .build();

        Notification saved = notificationRepository.save(notification);
        NotificationResponse response = toResponse(saved);

        // Non-blocking WebSocket push so DB transactions are never affected
        try {
            messagingTemplate.convertAndSendToUser(
                    recipient.getEmail(),
                    "/queue/notifications",
                    response
            );
        } catch (Exception ex) {
            log.warn("WebSocket notification push failed for user {}: {}", recipient.getEmail(), ex.getMessage());
        }

        return response;
    }

    @Override
    @Transactional
    public NotificationResponse notifyAdmins(String type, String title, String message, String referenceId) {
        Notification notification = Notification.builder()
                .recipient(null)
                .targetRole("ADMIN")
                .type(type)
                .title(title)
                .message(message)
                .referenceId(referenceId)
                .build();

        Notification saved = notificationRepository.save(notification);
        NotificationResponse response = toResponse(saved);

        try {
            messagingTemplate.convertAndSend("/topic/admin/notifications", response);
        } catch (Exception ex) {
            log.warn("WebSocket admin broadcast failed: {}", ex.getMessage());
        }

        return response;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<NotificationResponse> getMyNotifications(Long userId, int page, int size) {
        int safeSize = Math.min(Math.max(size, 1), 50);
        return notificationRepository
                .findByRecipientIdOrderByCreatedAtDesc(userId, PageRequest.of(Math.max(page, 0), safeSize))
                .map(this::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public long getUnreadCount(Long userId) {
        return notificationRepository.countByRecipientIdAndReadFalse(userId);
    }

    @Override
    @Transactional
    public NotificationResponse markAsRead(Long notificationId, Long userId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found: " + notificationId));

        if (notification.getRecipient() == null || !notification.getRecipient().getId().equals(userId)) {
            throw new UnauthorizedException("You cannot modify this notification");
        }

        notification.setRead(true);
        return toResponse(notificationRepository.save(notification));
    }

    @Override
    @Transactional
    public int markAllAsRead(Long userId) {
        return notificationRepository.markAllAsReadByRecipientId(userId);
    }

    private NotificationResponse toResponse(Notification n) {
        return NotificationResponse.builder()
                .id(n.getId())
                .type(n.getType())
                .title(n.getTitle())
                .message(n.getMessage())
                .referenceId(n.getReferenceId())
                .read(n.isRead())
                .createdAt(n.getCreatedAt())
                .build();
    }
}
