package com.mycompany.chatrealtime.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TypingResponse {
    private Long conversationId;
    private Long userId;
    private String username;
    private Boolean isTyping;
}
