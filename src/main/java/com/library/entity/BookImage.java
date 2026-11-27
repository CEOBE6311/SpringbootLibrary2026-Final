package com.library.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "book_image")
public class BookImage extends BaseEntity {

    @Column(name = "bookId", length = 36, nullable = false, columnDefinition = "char(36)")
    private String bookId;

    @Column(name = "fileName", length = 255)
    private String fileName;

    /** 相对访问路径，例如 /uploads/books/xxx.jpg */
    @Column(name = "url", length = 500)
    private String url;

    @Column(name = "sortOrder")
    private Integer sortOrder;
}
