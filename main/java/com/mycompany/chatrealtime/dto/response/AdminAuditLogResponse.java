package com.mycompany.chatrealtime.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminAuditLogResponse {
    private Long logId;
    private String adminUsername;
    private String action;
    private Long targetUserId;
    private String targetUsername;
    private String targetResource;
    private String details;
    private String ipAddress;
    private LocalDateTime createdAt;
}
