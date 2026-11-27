package com.library.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "bookcopy")
public class BookCopy extends BaseEntity {

    @Column(name = "bookId", length = 36, columnDefinition = "char(36)")
    private String bookId;

    @Column(name = "isBorrowed")
    private boolean borrowed;
}
