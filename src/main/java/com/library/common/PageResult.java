package com.library.common;

import org.springframework.data.domain.Page;

import java.util.List;
import java.util.function.Function;

public record PageResult<T>(List<T> records, long total, int page, int size, int pages) {

    public static <S, T> PageResult<T> of(Page<S> source, Function<S, T> mapper) {
        return new PageResult<>(
                source.getContent().stream().map(mapper).toList(),
                source.getTotalElements(),
                source.getNumber() + 1,
                source.getSize(),
                source.getTotalPages()
        );
    }

    public static <T> PageResult<T> empty(int page, int size) {
        return new PageResult<>(List.of(), 0, page, size, 0);
    }
}
