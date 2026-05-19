package com.liveChat.livechatservice.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@EntityListeners(AuditingEntityListener.class)
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChatMessage {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String displayName;
    private UUID senderId; // ID of the user/admin who sent the message
    private String senderType; // 'guest', 'authenticated', or 'admin'

    private UUID receiverId; // ID of the user who is the recipient of the message
    private String receiverType; // 'guest', 'authenticated', or 'admin'
    private String content;
    private LocalDateTime timestamp;

    // Getters and setters
}