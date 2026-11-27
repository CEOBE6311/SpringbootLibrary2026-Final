package com.library.repository;

import com.library.entity.BookCopy;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BookCopyRepository extends JpaRepository<BookCopy, String> {
    List<BookCopy> findByBookIdOrderByCreateTimeAsc(String bookId);
    long countByBookId(String bookId);
    long countByBookIdAndBorrowedTrue(String bookId);
    Optional<BookCopy> findFirstByBookIdAndBorrowedFalseOrderByCreateTimeAsc(String bookId);
}
