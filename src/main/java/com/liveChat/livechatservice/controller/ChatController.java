package com.liveChat.livechatservice.controller;

import com.liveChat.livechatservice.model.ChatMessage;
import com.liveChat.livechatservice.service.ChatService;
import com.liveChat.livechatservice.utill.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import java.security.Principal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Controller
@RequiredArgsConstructor
public class ChatController {
    private final ChatService chatService;
    private final JwtService jwtService; // Inject the JwtService
    private final SimpMessagingTemplate simpMessagingTemplate;
    @MessageMapping("/sendMessage")
    @SendTo("/topic/public")
    public ChatMessage sendMessage(@Payload ChatMessage chatMessage, SimpMessageHeaderAccessor headerAccessor) {
        String token = (String) headerAccessor.getSessionAttributes().get("jwtToken");
        List<String> roles = (List<String>) headerAccessor.getSessionAttributes().get("roles");
        boolean isAdminOrManager = isAdmin(roles);
        if (isAdminOrManager) {
            chatMessage.setSenderId(jwtService.extractUserIdFromToken(token)); // Set admin's UUID
            chatMessage.setDisplayName(jwtService.getDisplayName(token));
            chatMessage.setSenderType("admin");
            chatMessage.setReceiverType("user");
        } else {
            chatMessage.setSenderId(jwtService.extractUserIdFromToken(token)); // Set user's UUID
            chatMessage.setDisplayName(jwtService.getDisplayName(token));
            chatMessage.setSenderType("user");
            chatMessage.setReceiverType("admin");
        }
        chatService.handleIncomingMessage(chatMessage);
        return chatMessage;
    }

    @MessageMapping("/lastMessages")
    public void handleLastMessagesRequest(SimpMessageHeaderAccessor headerAccessor, @Header("destinationUser") Optional<UUID> destinationUserId) {
        System.out.println("lastmessage");
        String token = (String) headerAccessor.getSessionAttributes().get("jwtToken");
        if(destinationUserId != null) {
            UUID userId = destinationUserId.orElse(jwtService.extractUserIdFromToken(token));
            UUID adminID = jwtService.extractUserIdFromToken(token);
            chatService.sendLastMessagesAdmin(userId,adminID);
        }else {
            UUID userId = jwtService.extractUserIdFromToken(token);
            chatService.sendLastMessages(userId);
        }
    }

    private boolean isAdmin(List<String> roles) {
        return roles != null && (roles.contains("ROLE_ADMIN") || roles.contains("ROLE_MANAGER"));
    }


    private UUID extractUserId(Principal principal) {
        // Assuming the principal's name is the user ID:
        return UUID.fromString(principal.getName());
        // Adjust this based on how your principal object stores the user ID.
    }

    private UUID extractAdminId(Principal principal) {
        // Assuming the principal's name is the admin ID:
        return UUID.fromString(principal.getName());
        // Adjust this based on how your principal object stores the admin ID.
    }
}