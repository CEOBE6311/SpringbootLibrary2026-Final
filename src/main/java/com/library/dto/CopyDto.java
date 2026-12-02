package com.library.dto;

import com.library.entity.BookCopy;

import java.time.LocalDateTime;

public record CopyDto(String id, String bookId, boolean isBorrowed, LocalDateTime createTime) {
    public static CopyDto from(BookCopy copy) {
        return new CopyDto(copy.getId(), copy.getBookId(), copy.isBorrowed(), copy.getCreateTime());
    }
}
