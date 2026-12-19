package com.library.dto;

import java.util.List;

public record AiSearchResponse(
        List<BookDto> records,
        long total,
        String explanation,
        boolean aiUsed
) {
}
