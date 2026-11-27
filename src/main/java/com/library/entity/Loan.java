package com.library.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "loan")
public class Loan extends BaseEntity {

    @Column(name = "bookCopyId", length = 36, columnDefinition = "char(36)")
    private String bookCopyId;

    @Column(name = "userId", length = 36, columnDefinition = "char(36)")
    private String userId;

    @Column(name = "borrowDate")
    private LocalDateTime borrowDate;

    @Column(name = "returnDate")
    private LocalDateTime returnDate;

    @Column(name = "dueDate")
    private LocalDateTime dueDate;

    @Column(name = "status", length = 10)
    private String status;
}
