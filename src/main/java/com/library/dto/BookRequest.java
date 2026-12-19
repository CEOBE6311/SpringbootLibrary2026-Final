package com.library.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record BookRequest(
        @NotBlank(message = "书名不能为空") String title,
        @NotBlank(message = "作者不能为空") String author,
        @NotBlank(message = "类型不能为空") String type,
        @NotBlank(message = "出版社不能为空") String publisher,
        @NotNull(message = "还书期限不能为空") Integer days,
        @NotNull(message = "价格不能为空") Double price,
        Integer stock,
        String introduction,
        String location,
        String tags
) {
}
