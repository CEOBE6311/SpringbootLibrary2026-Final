package com.library.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AiBookClassifyRequest(
        @NotBlank(message = "书名不能为空")
        @Size(max = 30, message = "书名不能超过 30 个字符")
        String title,
        @Size(max = 30, message = "作者不能超过 30 个字符")
        String author,
        @Size(max = 20, message = "出版社不能超过 20 个字符")
        String publisher,
        @Size(max = 512, message = "简介不能超过 512 个字符")
        String introduction
) {
}
