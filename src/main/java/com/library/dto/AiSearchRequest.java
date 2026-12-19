package com.library.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AiSearchRequest(
        @NotBlank(message = "请输入自然语言检索内容")
        @Size(max = 200, message = "检索内容不能超过 200 个字符")
        String query
) {
}
