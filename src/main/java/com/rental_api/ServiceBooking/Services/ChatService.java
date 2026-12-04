package com.rental_api.ServiceBooking.Services;

import com.rental_api.ServiceBooking.Dto.Response.ChatContactResponse;
import com.rental_api.ServiceBooking.Dto.Response.ChatMessageResponse;
import com.rental_api.ServiceBooking.Dto.Response.ConversationSummaryResponse;
import org.springframework.data.domain.Page;

import java.util.List;

public interface ChatService {

    ChatMessageResponse sendMessage(Long senderId, Long recipientId, String content);

    void sendTypingEvent(Long senderId, Long recipientId, boolean typing);

    Page<ChatMessageResponse> getConversationHistory(Long currentUserId, Long partnerId, int page, int size);

    List<ConversationSummaryResponse> getMyConversations(Long currentUserId);

    List<ChatContactResponse> getContacts(Long currentUserId);

    int markConversationAsRead(Long currentUserId, Long partnerId);

    long getTotalUnreadCount(Long currentUserId);
}
