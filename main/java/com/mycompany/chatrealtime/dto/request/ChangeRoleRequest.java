package com.mycompany.chatrealtime.dto.request;

import com.mycompany.chatrealtime.entity.user.RoleName;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChangeRoleRequest {
    @NotNull(message = "User ID is required")
    private Long userId;

    @NotEmpty(message = "At least one role is required")
    private Set<RoleName> roles;
}
