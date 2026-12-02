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
public class ChatMessageResponse {
    private Long id;
    private String conversationId;
    private Long senderId;
    private String senderName;
    private String senderEmail;
    private String senderAvatar;
    private Long recipientId;
    private String recipientName;
    private String recipientEmail;
    private String content;
    private boolean read;
    private LocalDateTime createdAt;
}
