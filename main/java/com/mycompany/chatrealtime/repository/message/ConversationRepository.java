package com.mycompany.chatrealtime.repository.message;

import com.mycompany.chatrealtime.entity.message.Conversation;
import com.mycompany.chatrealtime.entity.message.ConversationType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ConversationRepository extends JpaRepository<Conversation, Long> {
    // Tìm conversation DIRECT giữa 2 users
    @Query("SELECT c FROM Conversation c " +
            "JOIN c.participants p1 " +
            "JOIN c.participants p2 " +
            "WHERE c.conversationType = :type " +
            "AND p1.user.userId = :userId1 " +
            "AND p2.user.userId = :userId2 " +
            "AND p1.user.userId != p2.user.userId")
    Optional<Conversation> findDirectConversationBetweenUsers(
            @Param("userId1") Long userId1,
            @Param("userId2") Long userId2,
            @Param("type") ConversationType type
    );

    // Lấy tất cả conversations của một user
    @Query("SELECT DISTINCT c FROM Conversation c " +
            "JOIN c.participants p " +
            "WHERE p.user.userId = :userId " +
            "ORDER BY c.updatedAt DESC")
    List<Conversation> findUserConversations(@Param("userId") Long userId);
}
