package com.library.dto;

import java.time.LocalDateTime;

public record LoanDto(
        String id,
        String copyId,
        String bookId,
        String bookTitle,
        String userId,
        String userName,
        LocalDateTime borrowDate,
        LocalDateTime dueDate,
        LocalDateTime returnDate,
        String status,
        boolean overdue
) {
}
