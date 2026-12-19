package com.library.dto;

import java.time.LocalDateTime;
import java.util.List;

public record BookDto(
        String id,
        String title,
        String author,
        String type,
        String publisher,
        Integer days,
        Double price,
        Integer stock,
        String status,
        String introduction,
        String location,
        String tags,
        LocalDateTime createTime,
        long totalCopies,
        long borrowedCopies,
        String coverUrl,
        List<BookImageDto> images
) {
}
