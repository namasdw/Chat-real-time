package com.mycompany.chatrealtime.dto.response.User;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OnlineUsersResponse {
    private Long totalOnline;
    private List<UserSummaryResponse> users;
}
