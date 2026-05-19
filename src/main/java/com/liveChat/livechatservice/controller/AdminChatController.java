package com.liveChat.livechatservice.controller;

import com.liveChat.livechatservice.dto.*;
import com.liveChat.livechatservice.dto.page.PagedResponseDTO;
import com.liveChat.livechatservice.model.ChatMessage;
import com.liveChat.livechatservice.service.ChatService;
import com.liveChat.livechatservice.utill.JwtService;
import com.liveChat.livechatservice.utill.Mapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@RestController
@RequiredArgsConstructor
@RequestMapping("/admin")
public class AdminChatController {

    private final ChatService chatService;
    private final JwtService jwtService;
    private final Mapper mapper;
    @GetMapping("/messages")
    public ResponseEntity<PagedResponseDTO<UserMessageDTO>> getUserMessages(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {

        int zeroBasedPage = page - 1;
        Pageable pageable = PageRequest.of(zeroBasedPage, size);

        Page<ChatMessage> chatMessagesPage = chatService.getAllMessages(zeroBasedPage, size);

        // Group messages and get the latest message for each user
        Map<UUID, ChatMessage> latestMessageByUser = chatMessagesPage.getContent().stream()
                .filter(chatMessage -> "user".equals(chatMessage.getSenderType()) || "user".equals(chatMessage.getReceiverType())) // Filter messages sent or received by users
                .collect(Collectors.toMap(
                        chatMessage -> chatMessage.getReceiverId() != null ? chatMessage.getReceiverId() : chatMessage.getSenderId(),
                        Function.identity(),
                        (existing, replacement) -> existing.getTimestamp().isBefore(replacement.getTimestamp()) ? replacement : existing
                ));

        // Convert the latest messages for each user to UserMessageDTO
        List<UserMessageDTO> userMessages = latestMessageByUser.values().stream()
                .map(chatMessage -> {
                    UUID userId = chatMessage.getReceiverId() != null ? chatMessage.getReceiverId() : chatMessage.getSenderId();

                    UserDTO userDTO = new UserDTO();
                    userDTO.setId(userId);
                    userDTO.setDisplayName(chatMessage.getDisplayName());

                    MessageDTO messageDTO = new MessageDTO();
                    messageDTO.setId(chatMessage.getId());
                    messageDTO.setContent(chatMessage.getContent());
                    messageDTO.setTimestamp(chatMessage.getTimestamp());
                    messageDTO.setSenderType(chatMessage.getSenderType());

                    UserMessageDTO userMessageDTO = new UserMessageDTO();
                    userMessageDTO.setUser(userDTO);
                    userMessageDTO.setLastMessage(messageDTO);

                    return userMessageDTO;
                })
                .collect(Collectors.toList());

        Page<UserMessageDTO> userMessagesPage = new PageImpl<>(userMessages, pageable, latestMessageByUser.size());

        PagedResponseDTO<UserMessageDTO> responseDTO = mapper.toPagedResponseDTO(userMessagesPage);

        return ResponseEntity.ok(responseDTO);
    }
    // Updated method to include userId as a parameter
}
