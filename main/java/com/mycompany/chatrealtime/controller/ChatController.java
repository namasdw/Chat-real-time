package com.mycompany.chatrealtime.controller;

import com.mycompany.chatrealtime.dto.request.SendMessageRequest;
import com.mycompany.chatrealtime.dto.response.ApiResponse;
import com.mycompany.chatrealtime.dto.response.ConversationResponse;
import com.mycompany.chatrealtime.dto.response.MessageResponse;
import com.mycompany.chatrealtime.service.ChatService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
public class ChatController {
    private final ChatService chatService;

    @GetMapping("/conversations") //LẤY TẤT CẢ CONVERSATIONS CỦA USER
    public ResponseEntity<List<ConversationResponse>> getConversations(Authentication authentication) {
        String username = authentication.getName();
        List<ConversationResponse> conversations = chatService.getUserConversations(username);
        return ResponseEntity.ok(conversations);
    }

    @PostMapping("/conversations/{userId}") //TẠO HOẶC LẤY CONVERSATION VỚI USER KHÁC
    public ResponseEntity<ConversationResponse> getOrCreateConversation(
            Authentication authentication,
            @PathVariable Long userId) {
        String username = authentication.getName();
        ConversationResponse conversation = chatService.getOrCreateConversation(username, userId);
        return ResponseEntity.ok(conversation);
    }

    @PostMapping("/messages") //GỬI MESSAGE (REST API - backup cho WebSocket)
    public ResponseEntity<MessageResponse> sendMessage(
            Authentication authentication,
            @Valid @RequestBody SendMessageRequest request) {
        String username = authentication.getName();
        MessageResponse message = chatService.sendMessage(username, request);
        return ResponseEntity.ok(message);
    }

    @GetMapping("/conversations/{conversationId}/messages") // LẤY MESSAGES TRONG CONVERSATION (PHÂN TRANG)
    public ResponseEntity<Page<MessageResponse>> getMessages(
            Authentication authentication,
            @PathVariable Long conversationId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size) {
        String username = authentication.getName();
        Page<MessageResponse> messages = chatService.getMessages(username, conversationId, page, size);
        return ResponseEntity.ok(messages);
    }

    //ĐÁNH DẤU ĐÃ ĐỌC MESSAGES
    @PostMapping("/conversations/{conversationId}/read")
    public ResponseEntity<ApiResponse> markAsRead(
            Authentication authentication,
            @PathVariable Long conversationId) {
        String username = authentication.getName();
        chatService.markMessagesAsRead(username, conversationId);
        return ResponseEntity.ok(ApiResponse.builder()
                .success(true)
                .message("Messages marked as read")
                .build());
    }

    @DeleteMapping("/messages/{messageId}") //XÓA MESSAGE
    public ResponseEntity<ApiResponse> deleteMessage(
            Authentication authentication,
            @PathVariable Long messageId) {
        String username = authentication.getName();
        chatService.deleteMessage(username, messageId);
        return ResponseEntity.ok(ApiResponse.builder()
                .success(true)
                .message("Message deleted successfully")
                .build());
    }
}
