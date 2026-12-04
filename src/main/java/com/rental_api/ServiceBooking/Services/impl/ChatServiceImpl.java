package com.rental_api.ServiceBooking.Services.impl;

import com.rental_api.ServiceBooking.Dto.Response.ChatContactResponse;
import com.rental_api.ServiceBooking.Dto.Response.ChatMessageResponse;
import com.rental_api.ServiceBooking.Dto.Response.ConversationSummaryResponse;
import com.rental_api.ServiceBooking.Entity.ChatMessage;
import com.rental_api.ServiceBooking.Entity.Role;
import com.rental_api.ServiceBooking.Entity.User;
import com.rental_api.ServiceBooking.Exception.BadRequestException;
import com.rental_api.ServiceBooking.Exception.UserNotFoundException;
import com.rental_api.ServiceBooking.Repository.ChatMessageRepository;
import com.rental_api.ServiceBooking.Repository.UserRepository;
import com.rental_api.ServiceBooking.Security.WebSocketSessionRegistry;
import com.rental_api.ServiceBooking.Services.ChatService;
import com.rental_api.ServiceBooking.Services.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class ChatServiceImpl implements ChatService {

    private final ChatMessageRepository chatMessageRepository;
    private final UserRepository userRepository;
    private final SimpMessagingTemplate messagingTemplate;
    private final NotificationService notificationService;
    private final WebSocketSessionRegistry sessionRegistry;

    @Override
    @Transactional
    public ChatMessageResponse sendMessage(Long senderId, Long recipientId, String content) {
        if (senderId.equals(recipientId)) {
            throw new BadRequestException("You cannot send a chat message to yourself");
        }
        if (content == null || content.isBlank()) {
            throw new BadRequestException("Message content cannot be blank");
        }

        User sender = userRepository.findById(senderId)
                .orElseThrow(() -> new UserNotFoundException("Sender not found: " + senderId));
        User recipient = userRepository.findById(recipientId)
                .orElseThrow(() -> new UserNotFoundException("Recipient not found: " + recipientId));

        String conversationId = ChatMessage.buildConversationId(senderId, recipientId);
        ChatMessage saved = chatMessageRepository.save(ChatMessage.builder()
                .conversationId(conversationId)
                .sender(sender)
                .recipient(recipient)
                .content(content.trim())
                .build());

        ChatMessageResponse response = toResponse(saved);

        // Push real-time message to both recipient and sender (for multi-tab sync)
        try {
            messagingTemplate.convertAndSendToUser(recipient.getEmail(), "/queue/messages", response);
            messagingTemplate.convertAndSendToUser(sender.getEmail(), "/queue/messages", response);
        } catch (Exception ex) {
            log.warn("WebSocket chat delivery failed for conversation {}: {}", conversationId, ex.getMessage());
        }

        // Send a real-time notification to the recipient
        String senderName = sender.getFullname() != null && !sender.getFullname().isBlank()
                ? sender.getFullname()
                : sender.getEmail();
        String preview = response.getContent().length() > 100
                ? response.getContent().substring(0, 100) + "..."
                : response.getContent();
        notificationService.notifyUser(
                recipient,
                "NEW_CHAT_MESSAGE",
                "New message from " + senderName,
                preview,
                conversationId
        );

        return response;
    }

    @Override
    @Transactional(readOnly = true)
    public void sendTypingEvent(Long senderId, Long recipientId, boolean typing) {
        if (senderId.equals(recipientId)) {
            return;
        }
        userRepository.findById(recipientId).ifPresent(recipient -> {
            try {
                messagingTemplate.convertAndSendToUser(
                        recipient.getEmail(),
                        "/queue/typing",
                        Map.of(
                                "senderId", senderId,
                                "conversationId", ChatMessage.buildConversationId(senderId, recipientId),
                                "typing", typing
                        )
                );
            } catch (Exception ex) {
                log.debug("Typing event delivery failed: {}", ex.getMessage());
            }
        });
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ChatMessageResponse> getConversationHistory(Long currentUserId, Long partnerId, int page, int size) {
        int safeSize = Math.min(Math.max(size, 1), 100);
        String conversationId = ChatMessage.buildConversationId(currentUserId, partnerId);
        return chatMessageRepository
                .findByConversationIdOrderByCreatedAtDesc(conversationId, PageRequest.of(Math.max(page, 0), safeSize))
                .map(this::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ConversationSummaryResponse> getMyConversations(Long currentUserId) {
        List<ChatMessage> latestMessages = chatMessageRepository.findLatestMessagesPerConversation(currentUserId);

        return latestMessages.stream().map(msg -> {
            User partner = msg.getSender().getId().equals(currentUserId)
                    ? msg.getRecipient()
                    : msg.getSender();
            long unread = chatMessageRepository
                    .countByConversationIdAndRecipientIdAndReadFalse(msg.getConversationId(), currentUserId);

            return ConversationSummaryResponse.builder()
                    .conversationId(msg.getConversationId())
                    .partnerId(partner.getId())
                    .partnerName(partner.getFullname() != null ? partner.getFullname() : partner.getEmail())
                    .partnerEmail(partner.getEmail())
                    .partnerAvatar(partner.getAvatarUrl())
                    .partnerOnline(sessionRegistry.isUserOnline(partner.getEmail()))
                    .lastMessage(msg.getContent())
                    .lastMessageAt(msg.getCreatedAt())
                    .unreadCount(unread)
                    .build();
        }).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ChatContactResponse> getContacts(Long currentUserId) {
        return userRepository.findAll().stream()
                .filter(u -> !u.getId().equals(currentUserId) && u.getStatus() == User.Status.ACTIVE)
                .map(u -> ChatContactResponse.builder()
                        .id(u.getId())
                        .fullname(u.getFullname() != null && !u.getFullname().isBlank() ? u.getFullname() : u.getEmail())
                        .email(u.getEmail())
                        .avatarUrl(u.getAvatarUrl())
                        .roles(u.getRoles().stream().map(Role::getName).toList())
                        .online(sessionRegistry.isUserOnline(u.getEmail()))
                        .build())
                .toList();
    }

    @Override
    @Transactional
    public int markConversationAsRead(Long currentUserId, Long partnerId) {
        String conversationId = ChatMessage.buildConversationId(currentUserId, partnerId);
        int updated = chatMessageRepository.markConversationAsRead(conversationId, currentUserId);

        if (updated > 0) {
            userRepository.findById(partnerId).ifPresent(partner -> {
                try {
                    messagingTemplate.convertAndSendToUser(
                            partner.getEmail(),
                            "/queue/read-receipts",
                            Map.of(
                                    "conversationId", conversationId,
                                    "readerId", currentUserId,
                                    "markedCount", updated
                            )
                    );
                } catch (Exception ex) {
                    log.debug("Read receipt push failed: {}", ex.getMessage());
                }
            });
        }

        return updated;
    }

    @Override
    @Transactional(readOnly = true)
    public long getTotalUnreadCount(Long currentUserId) {
        return chatMessageRepository.countByRecipientIdAndReadFalse(currentUserId);
    }

    private ChatMessageResponse toResponse(ChatMessage m) {
        return ChatMessageResponse.builder()
                .id(m.getId())
                .conversationId(m.getConversationId())
                .senderId(m.getSender().getId())
                .senderName(m.getSender().getFullname() != null ? m.getSender().getFullname() : m.getSender().getEmail())
                .senderEmail(m.getSender().getEmail())
                .senderAvatar(m.getSender().getAvatarUrl())
                .recipientId(m.getRecipient().getId())
                .recipientName(m.getRecipient().getFullname() != null ? m.getRecipient().getFullname() : m.getRecipient().getEmail())
                .recipientEmail(m.getRecipient().getEmail())
                .content(m.getContent())
                .read(m.isRead())
                .createdAt(m.getCreatedAt())
                .build();
    }
}
