package com.library.dto;

import com.library.entity.BookImage;

import java.time.LocalDateTime;

public record BookImageDto(String id, String fileName, String url, Integer sortOrder, LocalDateTime createTime) {
    public static BookImageDto from(BookImage image) {
        return new BookImageDto(image.getId(), image.getFileName(), image.getUrl(),
                image.getSortOrder(), image.getCreateTime());
    }
}
