package com.library.dto;

public record AiHealthResponse(
        boolean available,
        String model,
        String message
) {
}
