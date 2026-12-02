package com.rental_api.ServiceBooking.Repository;

import com.rental_api.ServiceBooking.Entity.ChatMessage;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {

    Page<ChatMessage> findByConversationIdOrderByCreatedAtDesc(String conversationId, Pageable pageable);

    long countByConversationIdAndRecipientIdAndReadFalse(String conversationId, Long recipientId);

    long countByRecipientIdAndReadFalse(Long recipientId);

    @Modifying
    @Query("UPDATE ChatMessage m SET m.read = true WHERE m.conversationId = :conversationId AND m.recipient.id = :recipientId AND m.read = false")
    int markConversationAsRead(@Param("conversationId") String conversationId, @Param("recipientId") Long recipientId);

    @Query("""
            SELECT m FROM ChatMessage m
            JOIN FETCH m.sender
            JOIN FETCH m.recipient
            WHERE m.id IN (
                SELECT MAX(m2.id) FROM ChatMessage m2
                WHERE m2.sender.id = :userId OR m2.recipient.id = :userId
                GROUP BY m2.conversationId
            )
            ORDER BY m.createdAt DESC
            """)
    List<ChatMessage> findLatestMessagesPerConversation(@Param("userId") Long userId);
}
