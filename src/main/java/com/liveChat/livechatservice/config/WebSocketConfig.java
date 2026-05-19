package com.liveChat.livechatservice.config;

import com.liveChat.livechatservice.exception.CustomException;
import com.liveChat.livechatservice.interceptor.CustomHandshakeInterceptor;
import com.liveChat.livechatservice.utill.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;
import org.springframework.web.socket.server.support.DefaultHandshakeHandler;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.security.Principal;
import java.util.*;
import java.util.stream.Collectors;

@Configuration
@EnableWebSocketMessageBroker
@RequiredArgsConstructor
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    private final JwtService jwtService;
    private final CustomHandshakeInterceptor customHandshakeInterceptor;

    @Override
    public void configureMessageBroker(MessageBrokerRegistry registry) {
        registry.enableSimpleBroker("/topic", "/queue");
        registry.setUserDestinationPrefix("/user");
        registry.setApplicationDestinationPrefixes("/app");
    }

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        // For clients that support native WebSocket
        registry.addEndpoint("/chat")
                .setAllowedOrigins("*") // Adjust as necessary
                .addInterceptors(customHandshakeInterceptor)
                .setHandshakeHandler(new DefaultHandshakeHandler() {
                    @Override
                    protected Principal determineUser(ServerHttpRequest request, WebSocketHandler wsHandler, Map<String, Object> attributes) {
                        return determinePrincipalFromToken(request, attributes);
                    }
                });

        // For clients that do not support native WebSocket, using SockJS
        registry.addEndpoint("/chat")
                .setAllowedOrigins("*") // Adjust as necessary
                .addInterceptors(customHandshakeInterceptor)
                .withSockJS();
    }

    private Principal determinePrincipalFromToken(ServerHttpRequest request, Map<String, Object> attributes) {
        String token = extractToken(request);
        if (token != null) {
            try {
                if (jwtService.isTokenValid(token)) {
                    UUID userId = jwtService.extractUserIdFromToken(token);
                    return () -> userId.toString();
                } else {
                    // Handle token expiration
                    // You can throw a custom exception or return a special Principal
                    throw new CustomException("TOKEN_EXPIRED", "Token has expired", HttpStatus.UNAUTHORIZED);
                }
            } catch (CustomException e) {
                e.printStackTrace();
            }
        }
        return null;
    }

    private String extractToken(ServerHttpRequest request) {
        String query = request.getURI().getQuery();
        if (query == null || query.isEmpty()) {
            return null;
        }

        Map<String, List<String>> params = splitQuery(query);
        List<String> tokens = params.get("token");
        if (tokens != null && !tokens.isEmpty()) {
            return tokens.get(0);
        }
        return null;
    }

    private Map<String, List<String>> splitQuery(String query) {
        return Arrays.stream(query.split("&"))
                .map(this::splitQueryParameter)
                .collect(Collectors.groupingBy(AbstractMap.SimpleImmutableEntry::getKey,
                        Collectors.mapping(Map.Entry::getValue, Collectors.toList())));
    }

    private AbstractMap.SimpleImmutableEntry<String, String> splitQueryParameter(String it) {
        final int idx = it.indexOf("=");
        final String key = idx > 0 ? it.substring(0, idx) : it;
        final String value = idx > 0 && it.length() > idx + 1 ? it.substring(idx + 1) : null;
        return new AbstractMap.SimpleImmutableEntry<>(
                URLDecoder.decode(key, StandardCharsets.UTF_8),
                URLDecoder.decode(value, StandardCharsets.UTF_8)
        );
    }
}