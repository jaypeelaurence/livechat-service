package com.vitals.livechatservice.repository;

import com.vitals.livechatservice.model.ChatMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.PagingAndSortingRepository;

import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.query.Param;

public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long>,PagingAndSortingRepository<ChatMessage, Long> {

    @Query("SELECT m FROM ChatMessage m WHERE m.id IN (SELECT MAX(m2.id) FROM ChatMessage m2 GROUP BY COALESCE(m2.senderId, m2.receiverId)) ORDER BY m.timestamp DESC")
    Page<ChatMessage> findLatestMessagesByUser(Pageable pageable);
    List<ChatMessage> findTop10BySenderIdOrReceiverIdOrderByTimestampDesc(UUID senderId, UUID receiverId);
    List<ChatMessage> findBySenderId(UUID senderId);
    @Query("SELECT m FROM ChatMessage m WHERE (m.senderId = :userId OR m.receiverId = :userId OR m.receiverId IS NULL) ORDER BY m.timestamp DESC")
    List<ChatMessage> findChatHistoryWithUser(@Param("userId") UUID userId);
}