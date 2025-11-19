package com.mycompany.chatrealtime.service;

import com.mycompany.chatrealtime.dto.request.SendMessageRequest;
import com.mycompany.chatrealtime.dto.response.*;
import com.mycompany.chatrealtime.entity.message.Conversation;
import com.mycompany.chatrealtime.entity.message.ConversationParticipant;
import com.mycompany.chatrealtime.entity.message.ConversationType;
import com.mycompany.chatrealtime.entity.user.User;
import com.mycompany.chatrealtime.entity.message.Message;
import com.mycompany.chatrealtime.entity.message.MessageReadStatus;
import com.mycompany.chatrealtime.exception.BadRequestException;
import com.mycompany.chatrealtime.exception.ResourceNotFoundException;
import com.mycompany.chatrealtime.repository.message.ConversationParticipantRepository;
import com.mycompany.chatrealtime.repository.message.ConversationRepository;
import com.mycompany.chatrealtime.repository.message.MessageReadStatusRepository;
import com.mycompany.chatrealtime.repository.message.MessageRepository;
import com.mycompany.chatrealtime.repository.user.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ChatService {
    private final ConversationRepository conversationRepository;
    private final ConversationParticipantRepository participantRepository;
    private final MessageRepository messageRepository;
    private final MessageReadStatusRepository readStatusRepository;
    private final UserRepository userRepository;
    private final SimpMessagingTemplate messagingTemplate;

    @Transactional // tạo conversation giữa 2 users
    public ConversationResponse getOrCreateConversation(String currentUsername, Long otherUserId) {
        User currentUser = userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        User otherUser = userRepository.findById(otherUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", otherUserId));

        if (currentUser.getUserId().equals(otherUserId)) {
            throw new BadRequestException("Cannot create conversation with yourself");
        }

        Conversation conversation = conversationRepository // Tìm conversation đã tồn tại
                .findDirectConversationBetweenUsers(
                        currentUser.getUserId(),
                        otherUserId,
                        ConversationType.DIRECT)
                .orElseGet(() -> {

                    Conversation newConv = Conversation.builder() // Tạo conversation mới
                            .conversationType(ConversationType.DIRECT)
                            .build();
                    newConv = conversationRepository.save(newConv);

                    ConversationParticipant p1 = ConversationParticipant.builder() // Thêm participants
                            .conversation(newConv)
                            .user(currentUser)
                            .build();

                    ConversationParticipant p2 = ConversationParticipant.builder()
                            .conversation(newConv)
                            .user(otherUser)
                            .build();

                    participantRepository.save(p1);
                    participantRepository.save(p2);

                    log.info("Created new conversation between {} and {}",
                            currentUsername, otherUser.getUsername());

                    return newConv;
                });

        return mapToConversationResponse(conversation, currentUser.getUserId());
    }

    @Transactional //Gửi message
    public MessageResponse sendMessage(String senderUsername, SendMessageRequest request) {
        User sender = userRepository.findByUsername(senderUsername)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        User receiver = userRepository.findById(request.getReceiverId())
                .orElseThrow(() -> new ResourceNotFoundException("Receiver not found"));

        ConversationResponse convResponse = getOrCreateConversation(senderUsername, request.getReceiverId()); // Lấy hoặc tạo conversation
        Conversation conversation = conversationRepository.findById(convResponse.getConversationId())
                .orElseThrow(() -> new ResourceNotFoundException("Conversation not found"));

        Message message = Message.builder() // Tạo message
                .conversation(conversation)
                .sender(sender)
                .content(request.getContent())
                .messageType(request.getMessageType())
                .fileUrl(request.getFileUrl())
                .fileName(request.getFileName())
                .fileSize(request.getFileSize())
                .build();

        message = messageRepository.save(message);

        conversation.setUpdatedAt(LocalDateTime.now()); // Update conversation timestamp
        conversationRepository.save(conversation);

        MessageResponse response = mapToMessageResponse(message, sender.getUserId());

        messagingTemplate.convertAndSendToUser( // Gửi message qua WebSocket đến receiverz
                receiver.getUsername(),
                "/queue/messages",
                response
        );

        log.info("Message sent from {} to {} in conversation {}",
                senderUsername, receiver.getUsername(), conversation.getConversationId());

        return response;
    }

    public Page<MessageResponse> getMessages(String username, Long conversationId, int page, int size) { //Lấy messages trong conversation (phân trang)
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Conversation conversation = conversationRepository.findById(conversationId) // Verify user là participant
                .orElseThrow(() -> new ResourceNotFoundException("Conversation not found"));

        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<Message> messages = messageRepository.findByConversation_ConversationIdAndIsDeletedFalse(
                conversationId, pageable);

        return messages.map(msg -> mapToMessageResponse(msg, user.getUserId()));
    }

    @Transactional //Đánh dấu đã đọc messages
    public void markMessagesAsRead(String username, Long conversationId) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Conversation conversation = conversationRepository.findById(conversationId)
                .orElseThrow(() -> new ResourceNotFoundException("Conversation not found"));

        Pageable pageable = PageRequest.of(0, 100); // Lấy tất cả unread messages
        List<Message> unreadMessages = messageRepository
                .findByConversation_ConversationIdAndIsDeletedFalse(conversationId, pageable)
                .getContent()
                .stream()
                .filter(msg -> !msg.getSender().getUserId().equals(user.getUserId()))
                .filter(msg -> !readStatusRepository.existsByMessage_MessageIdAndUser_UserId(
                        msg.getMessageId(), user.getUserId()))
                .collect(Collectors.toList());

        for (Message message : unreadMessages) { //Mark as read
            MessageReadStatus readStatus = MessageReadStatus.builder()
                    .message(message)
                    .user(user)
                    .build();
            readStatusRepository.save(readStatus);
        }

        if (!unreadMessages.isEmpty()) { // Notify sender
            Message lastMessage = unreadMessages.get(0);
            User sender = lastMessage.getSender();

            ChatNotification notification = ChatNotification.builder()
                    .type("MESSAGE_READ")
                    .conversationId(conversationId)
                    .userId(user.getUserId())
                    .username(user.getUsername())
                    .build();

            messagingTemplate.convertAndSendToUser(
                    sender.getUsername(),
                    "/queue/notifications",
                    notification
            );
        }

        log.info("Marked {} messages as read in conversation {}", unreadMessages.size(), conversationId);
    }

    public List<ConversationResponse> getUserConversations(String username) { // Lấy tất cả conversations của user
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        List<Conversation> conversations = conversationRepository.findUserConversations(user.getUserId());

        return conversations.stream()
                .map(conv -> mapToConversationResponse(conv, user.getUserId()))
                .collect(Collectors.toList());
    }

    @Transactional //Xóa message
    public void deleteMessage(String username, Long messageId) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Message message = messageRepository.findById(messageId)
                .orElseThrow();

        if (!message.getSender().getUserId().equals(user.getUserId())) { // Chỉ sender mới có thể xóa
            throw new BadRequestException("You can only delete your own messages");
        }

        message.setIsDeleted(true);
        message.setContent("[Message deleted]");
        messageRepository.save(message);

        log.info("Message {} deleted by {}", messageId, username);
    }

    //Helper Methods
    private ConversationResponse mapToConversationResponse(Conversation conversation, Long currentUserId) {
        List<ParticipantInfo> participants = participantRepository
                .findByConversation_ConversationId(conversation.getConversationId())
                .stream()
                .map(this::mapToParticipantInfo)
                .collect(Collectors.toList());

        // Lấy message cuối cùng
        MessageResponse lastMessage = null;
        List<Message> lastMessages = messageRepository.findLastMessage(
                conversation.getConversationId(), PageRequest.of(0, 1));
        if (!lastMessages.isEmpty()) {
            lastMessage = mapToMessageResponse(lastMessages.get(0), currentUserId);
        }

        // Đếm unread messages
        Long unreadCount = messageRepository.countUnreadMessages(
                conversation.getConversationId(), currentUserId);

        return ConversationResponse.builder()
                .conversationId(conversation.getConversationId())
                .conversationType(conversation.getConversationType())
                .participants(participants)
                .lastMessage(lastMessage)
                .unreadCount(unreadCount)
                .createdAt(conversation.getCreatedAt())
                .updatedAt(conversation.getUpdatedAt())
                .build();
    }

    private MessageResponse mapToMessageResponse(Message message, Long currentUserId) {
        User sender = message.getSender();
        boolean isRead = readStatusRepository.existsByMessage_MessageIdAndUser_UserId(
                message.getMessageId(), currentUserId);

        return MessageResponse.builder()
                .messageId(message.getMessageId())
                .conversationId(message.getConversation().getConversationId())
                .senderId(sender.getUserId())
                .senderUsername(sender.getUsername())
                .senderFullName(sender.getFullName())
                .senderAvatarUrl(sender.getAvatarUrl())
                .content(message.getContent())
                .messageType(message.getMessageType())
                .fileUrl(message.getFileUrl())
                .fileName(message.getFileName())
                .fileSize(message.getFileSize())
                .isEdited(message.getIsEdited())
                .isDeleted(message.getIsDeleted())
                .isRead(isRead)
                .createdAt(message.getCreatedAt())
                .updatedAt(message.getUpdatedAt())
                .build();
    }

    private ParticipantInfo mapToParticipantInfo(ConversationParticipant participant) {
        User user = participant.getUser();
        return ParticipantInfo.builder()
                .userId(user.getUserId())
                .username(user.getUsername())
                .fullName(user.getFullName())
                .avatarUrl(user.getAvatarUrl())
                .status(user.getStatus())
                .lastSeen(user.getLastSeen())
                .isMuted(participant.getIsMuted())
                .build();
    }
}
