package com.mycompany.chatrealtime.repository.message;

import com.mycompany.chatrealtime.entity.message.MessageReadStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface MessageReadStatusRepository extends JpaRepository<MessageReadStatus, Long> {
    Optional<MessageReadStatus> findByMessage_MessageIdAndUser_UserId(
            Long messageId, Long userId);

    boolean existsByMessage_MessageIdAndUser_UserId(Long messageId, Long userId);
}
