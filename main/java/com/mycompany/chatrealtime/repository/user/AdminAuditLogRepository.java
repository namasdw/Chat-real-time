package com.mycompany.chatrealtime.repository.user;

import com.mycompany.chatrealtime.entity.user.AdminAuditLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AdminAuditLogRepository extends JpaRepository<AdminAuditLog, Long> {
    Page<AdminAuditLog> findByAdminUser_UserId(Long adminUserId, Pageable pageable);
    Page<AdminAuditLog> findByTargetUserId(Long targetUserId, Pageable pageable);

    @Query("SELECT a FROM AdminAuditLog a WHERE a.createdAt BETWEEN :startDate AND :endDate")
    List<AdminAuditLog> findLogsBetweenDates(@Param("startDate") LocalDateTime startDate,
                                             @Param("endDate") LocalDateTime endDate);

    @Query("SELECT a FROM AdminAuditLog a WHERE a.action = :action")
    Page<AdminAuditLog> findByAction(@Param("action") String action, Pageable pageable);
}
