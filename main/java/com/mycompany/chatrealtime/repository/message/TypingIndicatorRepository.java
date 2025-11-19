package com.mycompany.chatrealtime.repository.message;

import com.mycompany.chatrealtime.entity.message.TypingIndicator;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface TypingIndicatorRepository extends JpaRepository<TypingIndicator, Long> {
    Optional<TypingIndicator> findByConversation_ConversationIdAndUser_UserId(
            Long conversationId, Long userId);

    List<TypingIndicator> findByConversation_ConversationIdAndIsTypingTrue(
            Long conversationId);

    // Xóa typing indicators cũ (>5 giây)
    void deleteByLastUpdatedBefore(LocalDateTime threshold);
}
