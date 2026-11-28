package com.library.dto;

public record RegisterRequest(
        String name,
        String password,
        String phone,
        String role,
        String major,
        Integer permissionLevel,
        String entryTime,
        String area,
        String duty,
        String grade,
        String college,
        String title
) {
}
