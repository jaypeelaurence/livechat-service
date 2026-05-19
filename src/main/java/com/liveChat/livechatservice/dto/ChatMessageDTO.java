package com.liveChat.livechatservice.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class ChatMessageDTO {
    private Long id;
    private UUID senderId;
    private UUID receiverId; // or List<String> for group chat
    private String content;
    private LocalDateTime timestamp;
    private boolean isRead;

    // Constructors, getters, and setters
}