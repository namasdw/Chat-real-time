package com.mycompany.chatrealtime.dto.response.workspace;

import com.mycompany.chatrealtime.entity.user.UserStatus;
import com.mycompany.chatrealtime.entity.workspace.WorkspaceRole;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WorkspaceMemberResponse {
    private Long memberId;
    private Long userId;
    private String username;
    private String fullName;
    private String email;
    private String avatarUrl;
    private WorkspaceRole role;
    private UserStatus status;
    private LocalDateTime joinedAt;
}
