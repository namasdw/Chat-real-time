package com.mycompany.chatrealtime.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChatNotification {
    private String type; // NEW_MESSAGE, MESSAGE_READ, USER_ONLINE, USER_OFFLINE
    private Long conversationId;
    private MessageResponse message;
    private Long userId;
    private String username;
}
