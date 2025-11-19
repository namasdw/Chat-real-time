package com.mycompany.chatrealtime.repository.message;

import com.mycompany.chatrealtime.entity.message.Message;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface MessageRepository extends JpaRepository<Message, Long> {
    // Lấy messages trong conversation (phân trang)
    Page<Message> findByConversation_ConversationIdAndIsDeletedFalse(
            Long conversationId, Pageable pageable);

    // Lấy messages sau một thời điểm (để load new messages)
    List<Message> findByConversation_ConversationIdAndCreatedAtAfterAndIsDeletedFalse(
            Long conversationId, LocalDateTime after);

    // Đếm unread messages
    @Query("SELECT COUNT(m) FROM Message m " +
            "WHERE m.conversation.conversationId = :conversationId " +
            "AND m.sender.userId != :userId " +
            "AND m.isDeleted = false " +
            "AND NOT EXISTS (" +
            "   SELECT r FROM MessageReadStatus r " +
            "   WHERE r.message.messageId = m.messageId " +
            "   AND r.user.userId = :userId" +
            ")")
    Long countUnreadMessages(@Param("conversationId") Long conversationId,
                             @Param("userId") Long userId);

    // Lấy tin nhắn cuối cùng trong conversation
    @Query("SELECT m FROM Message m " +
            "WHERE m.conversation.conversationId = :conversationId " +
            "AND m.isDeleted = false " +
            "ORDER BY m.createdAt DESC")
    List<Message> findLastMessage(@Param("conversationId") Long conversationId, Pageable pageable);
}
