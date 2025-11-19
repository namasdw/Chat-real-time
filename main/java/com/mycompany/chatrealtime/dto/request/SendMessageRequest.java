package com.mycompany.chatrealtime.dto.request;

import com.mycompany.chatrealtime.entity.message.MessageType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SendMessageRequest {
    @NotNull(message = "Receiver ID is required")
    private Long receiverId;

    @NotBlank(message = "Message content is required")
    private String content;

    @Builder.Default
    private MessageType messageType = MessageType.TEXT;
    private String fileUrl;
    private String fileName;
    private Long fileSize;
}
