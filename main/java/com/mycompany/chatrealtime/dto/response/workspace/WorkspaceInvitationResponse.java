package com.mycompany.chatrealtime.dto.response.workspace;

import com.mycompany.chatrealtime.entity.workspace.InvitationStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WorkspaceInvitationResponse {
    private Long invitationId;
    private Long workspaceId;
    private String workspaceName;
    private String inviterUsername;
    private String inviterFullName;
    private String inviteeEmail;
    private String token;
    private InvitationStatus status;
    private LocalDateTime expiresAt;
    private LocalDateTime createdAt;
}
