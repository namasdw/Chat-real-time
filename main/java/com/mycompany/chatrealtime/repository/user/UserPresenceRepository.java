package com.mycompany.chatrealtime.repository.user;

import com.mycompany.chatrealtime.entity.user.UserPresence;
import com.mycompany.chatrealtime.entity.user.UserStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
    public interface UserPresenceRepository extends JpaRepository<UserPresence, Long> {
        Optional<UserPresence> findByUser_UserId(Long userId);
        List<UserPresence> findByStatus(UserStatus status);

        @Modifying
        @Query("UPDATE UserPresence p SET p.status = :status, p.lastActivity = :lastActivity WHERE p.user.userId = :userId")
        void updatePresenceStatus(@Param("userId") Long userId,
                                  @Param("status") UserStatus status,
                                  @Param("lastActivity") LocalDateTime lastActivity);

        @Query("SELECT p FROM UserPresence p WHERE p.lastActivity < :threshold AND p.status != 'OFFLINE'")
        List<UserPresence> findInactivePresences(@Param("threshold") LocalDateTime threshold);
}
