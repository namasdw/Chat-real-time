package com.mycompany.chatrealtime.repository.message;

import com.mycompany.chatrealtime.entity.message.ConversationParticipant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ConversationParticipantRepository extends JpaRepository<ConversationParticipant, Long> {
    List<ConversationParticipant> findByConversation_ConversationId(Long conversationId);

    Optional<ConversationParticipant> findByConversation_ConversationIdAndUser_UserId(
            Long conversationId, Long userId);

    @Query("SELECT COUNT(p) FROM ConversationParticipant p " +
            "WHERE p.conversation.conversationId = :conversationId")
    Long countParticipants(@Param("conversationId") Long conversationId);
}
