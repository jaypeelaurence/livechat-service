package com.liveChat.livechatservice.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class MessageDTO {
    private Long id;
    private String content;
    private LocalDateTime timestamp;
    private String senderType;

    // Constructors, getters, and setters
}