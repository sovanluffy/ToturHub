package com.rental_api.ServiceBooking.Dto.Response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ConversationSummaryResponse {
    private String conversationId;
    private Long partnerId;
    private String partnerName;
    private String partnerEmail;
    private String partnerAvatar;
    private boolean partnerOnline;
    private String lastMessage;
    private LocalDateTime lastMessageAt;
    private long unreadCount;
}
