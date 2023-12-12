package com.vitals.livechatservice.dto;

import lombok.Data;

@Data
public class UserMessageDTO {
    private UserDTO user;
    private MessageDTO lastMessage;

    // Constructors, getters, and setters
}