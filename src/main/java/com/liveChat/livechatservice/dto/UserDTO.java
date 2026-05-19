package com.liveChat.livechatservice.dto;

import lombok.Data;

import java.util.UUID;

@Data
public class UserDTO {
    private UUID id;
    private String displayName;
//    private String name;
    // Constructors, getters, and setters
}