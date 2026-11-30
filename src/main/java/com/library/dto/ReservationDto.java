package com.library.dto;

import java.time.LocalDateTime;

public record ReservationDto(
        String id,
        String bookId,
        String bookTitle,
        String userId,
        String userName,
        String status,
        LocalDateTime createTime,
        LocalDateTime notifyTime
) {
}
