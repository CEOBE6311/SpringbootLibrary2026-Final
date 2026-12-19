package com.library.dto;

public record AiSource(
        String type,
        String title,
        String id
) {
    public static AiSource rule(String title) {
        return new AiSource("rule", title, null);
    }

    public static AiSource book(String title, String id) {
        return new AiSource("book", title, id);
    }
}
