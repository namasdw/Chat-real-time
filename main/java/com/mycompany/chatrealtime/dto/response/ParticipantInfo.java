package com.mycompany.chatrealtime.dto.response;

import com.mycompany.chatrealtime.entity.user.UserStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ParticipantInfo {
    private Long userId;
    private String username;
    private String fullName;
    private String avatarUrl;
    private UserStatus status;
    private LocalDateTime lastSeen;
    private Boolean isMuted;
}
