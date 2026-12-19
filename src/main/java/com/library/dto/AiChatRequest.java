package com.library.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AiChatRequest(
        @Size(max = 80, message = "会话标识过长")
        String sessionId,
        @NotBlank(message = "请输入问题")
        @Size(max = 500, message = "问题不能超过 500 个字符")
        String message
) {
}
