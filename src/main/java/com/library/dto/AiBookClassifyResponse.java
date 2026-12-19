package com.library.dto;

public record AiBookClassifyResponse(
        String type,
        String tags,
        String reason,
        boolean aiUsed
) {
}
