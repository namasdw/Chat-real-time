package com.mycompany.chatrealtime.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TypingRequest {
    @NotNull(message = "Conversation ID is required")
    private Long conversationId;

    @NotNull(message = "Typing status is required")
    private Boolean isTyping;
}
