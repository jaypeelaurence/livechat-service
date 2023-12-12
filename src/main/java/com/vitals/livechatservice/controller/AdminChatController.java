package com.vitals.livechatservice.controller;

import com.vitals.livechatservice.dto.*;
import com.vitals.livechatservice.dto.page.PagedResponseDTO;
import com.vitals.livechatservice.model.ChatMessage;
import com.vitals.livechatservice.service.ChatService;
import com.vitals.livechatservice.utill.JwtService;
import com.vitals.livechatservice.utill.Mapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;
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
            @RequestParam(defaultValue = "1") int page, // Set default page to 1
            @RequestParam(defaultValue = "10") int size) {

        int zeroBasedPage = page - 1;

        Page<ChatMessage> chatMessagesPage = chatService.getAllMessages(zeroBasedPage, size);


        List<UserMessageDTO> userMessages = chatMessagesPage.getContent().stream()
                .map(chatMessage -> {
                    UserDTO userDTO = new UserDTO();
                    userDTO.setId(chatMessage.getSenderId());
                    userDTO.setType(chatMessage.getSenderType());

                    MessageDTO messageDTO = new MessageDTO();
                    messageDTO.setId(chatMessage.getId());
                    messageDTO.setContent(chatMessage.getContent());
                    messageDTO.setTimestamp(chatMessage.getTimestamp());

                    UserMessageDTO userMessageDTO = new UserMessageDTO();
                    userMessageDTO.setUser(userDTO);
                    userMessageDTO.setLastMessage(messageDTO);

                    return userMessageDTO;
                })
                .collect(Collectors.toList());

        PagedResponseDTO<UserMessageDTO> responseDTO = mapper.toPagedResponseDTO(chatMessagesPage.map(chatMessage -> {
            UserDTO userDTO = new UserDTO();
            userDTO.setId(chatMessage.getSenderId());
            userDTO.setType(chatMessage.getSenderType());

            MessageDTO messageDTO = new MessageDTO();
            messageDTO.setId(chatMessage.getId());
            messageDTO.setContent(chatMessage.getContent());
            messageDTO.setTimestamp(chatMessage.getTimestamp());

            UserMessageDTO userMessageDTO = new UserMessageDTO();
            userMessageDTO.setUser(userDTO);
            userMessageDTO.setLastMessage(messageDTO);

            return userMessageDTO;
        }));

        return ResponseEntity.ok(responseDTO);
    }
    // Updated method to include userId as a parameter
    @PostMapping("/respond")
    public ResponseEntity<?> respondToMessage(@RequestHeader("Authorization") String token,
                                              @RequestBody AdminResponseDTO content,
                                              @RequestParam UUID userId) {
        System.out.println("Responding to userId: " + userId + " with message: " + content);
        chatService.directMessageToUser(jwtService.getUserID(token), userId,content.getContent());
        return ResponseEntity.ok().build();
    }
}
