package com.library.repository;

import com.library.entity.AiChatMessage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AiChatMessageRepository extends JpaRepository<AiChatMessage, String> {

    List<AiChatMessage> findByUserIdAndSessionIdOrderByCreateTimeAsc(String userId, String sessionId);

    List<AiChatMessage> findTop8ByUserIdAndSessionIdOrderByCreateTimeDesc(String userId, String sessionId);
}
