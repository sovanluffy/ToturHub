package com.rental_api.ServiceBooking.Services;

import com.rental_api.ServiceBooking.Dto.Response.NotificationResponse;
import com.rental_api.ServiceBooking.Entity.User;
import org.springframework.data.domain.Page;

public interface NotificationService {

    NotificationResponse notifyUser(User recipient, String type, String title, String message, String referenceId);

    NotificationResponse notifyAdmins(String type, String title, String message, String referenceId);

    Page<NotificationResponse> getMyNotifications(Long userId, int page, int size);

    long getUnreadCount(Long userId);

    NotificationResponse markAsRead(Long notificationId, Long userId);

    int markAllAsRead(Long userId);
}
