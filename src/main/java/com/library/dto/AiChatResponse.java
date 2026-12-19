package com.library.dto;

import java.util.List;

public record AiChatResponse(
        String sessionId,
        String answer,
        List<AiSource> sources,
        boolean found,
        boolean aiUsed
) {
}
