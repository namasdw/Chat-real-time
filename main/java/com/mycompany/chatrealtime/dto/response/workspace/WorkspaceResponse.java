package com.mycompany.chatrealtime.dto.response.workspace;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WorkspaceResponse {
    private Long workspaceId;
    private String name;
    private String description;
    private Long totalMembers;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
