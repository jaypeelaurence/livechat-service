package com.liveChat.livechatservice.service;

import com.liveChat.livechatservice.model.ChatMessage;
import com.liveChat.livechatservice.repository.ChatMessageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ChatService {

    private final ChatMessageRepository chatMessageRepository;
    private final SimpMessagingTemplate simpMessagingTemplate;
    public Page<ChatMessage> getAllMessages(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("timestamp").descending());
        return chatMessageRepository.findLatestMessagesByUser(pageable);
    }

    public void handleOutgoingMessage(ChatMessage chatMessage) {
        chatMessage.setTimestamp(LocalDateTime.now()); // Set the current timestamp
        chatMessageRepository.save(chatMessage);
        // Additional logic if needed
    }

    public void handleIncomingMessage(ChatMessage chatMessage) {
        chatMessage.setTimestamp(LocalDateTime.now()); // Set the current timestamp
        chatMessageRepository.save(chatMessage);
        // Additional logic for incoming messages
    }


    public List<ChatMessage> getLastTenMessages(UUID userId) {
        return chatMessageRepository.findChatHistoryWithUser(userId);
    }

    public void sendLastMessages(UUID userId) {
        List<ChatMessage> lastMessages = getLastTenMessages(userId);
        for (ChatMessage message : lastMessages) {
            simpMessagingTemplate.convertAndSendToUser(userId.toString(), "/queue/history", message);
        }
    }
    public void sendLastMessagesAdmin(UUID userId,UUID adminId) {
        List<ChatMessage> lastMessages = getLastTenMessages(userId);
        for (ChatMessage message : lastMessages) {
            simpMessagingTemplate.convertAndSendToUser(adminId.toString(), "/queue/history", message);
        }
    }
    public List<ChatMessage> getMessagesForUser(UUID userId) {
        // Implement this method to fetch messages for the user.
        // This might involve a custom query in ChatMessageRepository.
        return chatMessageRepository.findBySenderId(userId);
    }

    public List<ChatMessage> findChatHistoryWithUser(UUID userId) {
        // Implement the logic to fetch messages where the userId is involved with any admin
        return chatMessageRepository.findChatHistoryWithUser(userId);
    }
    @EventListener
    public void handleSessionDisconnect(SessionDisconnectEvent event) {
        String sessionId = event.getSessionId();
        // Remove the session from your tracking
    }

}