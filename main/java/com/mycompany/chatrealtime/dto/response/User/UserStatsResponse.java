package com.mycompany.chatrealtime.dto.response.User;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserStatsResponse {
    private Long totalUsers;
    private Long onlineUsers;
    private Long offlineUsers;
    private Long admins;
    private Long members;
    private Long guests;
}
