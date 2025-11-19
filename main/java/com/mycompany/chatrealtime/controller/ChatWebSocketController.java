package com.mycompany.chatrealtime.controller;

import com.mycompany.chatrealtime.dto.request.SendMessageRequest;
import com.mycompany.chatrealtime.dto.request.TypingRequest;
import com.mycompany.chatrealtime.dto.response.MessageResponse;
import com.mycompany.chatrealtime.dto.response.TypingResponse;
import com.mycompany.chatrealtime.service.ChatService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.messaging.simp.annotation.SendToUser;
import org.springframework.stereotype.Controller;

import java.security.Principal;

@Controller
@RequiredArgsConstructor
@Slf4j
public class ChatWebSocketController {
    private final ChatService chatService;
    private final SimpMessagingTemplate messagingTemplate;

    //Gửi message qua WebSocket
    @MessageMapping("/chat.send") //Client gửi đến: /app/chat.send
    @SendToUser("/queue/messages")// Server trả về: /user/queue/messages
    public MessageResponse sendMessage(@Payload SendMessageRequest request, Principal principal) {
        String username = principal.getName();
        log.info("Received message from {} to user {}", username, request.getReceiverId());

        return chatService.sendMessage(username, request);
    }

    // Hiện đnag gõ
    @MessageMapping("/chat.typing") // Client gửi đến: /app/chat.typing
    public void handleTyping(@Payload TypingRequest request, Principal principal) {
        String username = principal.getName();

        TypingResponse response = TypingResponse.builder()
                .conversationId(request.getConversationId())
                .userId(null) // sẽ set bởi service
                .username(username)
                .isTyping(request.getIsTyping())
                .build();

        messagingTemplate.convertAndSend(
                "/topic/conversation." + request.getConversationId() + ".typing",
                response
        );

        log.debug("User {} typing status: {} in conversation {}",
                username, request.getIsTyping(), request.getConversationId());
    }

    @MessageMapping("/chat.read") // Đánh dấu tin nhắn là đã đọc
    public void markAsRead(@Payload Long conversationId, Principal principal) {
        String username = principal.getName();
        chatService.markMessagesAsRead(username, conversationId);
        log.info("User {} marked messages as read in conversation {}", username, conversationId);
    }
}
