package com.library.repository;

import com.library.entity.BookImage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BookImageRepository extends JpaRepository<BookImage, String> {
    List<BookImage> findByBookIdOrderBySortOrderAscCreateTimeAsc(String bookId);
    long countByBookId(String bookId);
    void deleteByBookId(String bookId);
}
