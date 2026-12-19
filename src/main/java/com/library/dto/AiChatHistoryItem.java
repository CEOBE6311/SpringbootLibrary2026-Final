package com.library.dto;

import java.time.LocalDateTime;
import java.util.List;

public record AiChatHistoryItem(
        String role,
        String content,
        LocalDateTime createTime,
        List<AiSource> sources
) {
}
