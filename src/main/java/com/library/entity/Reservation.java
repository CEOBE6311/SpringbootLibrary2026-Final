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
@Table(name = "reservation")
public class Reservation extends BaseEntity {

    @Column(name = "bookId", length = 36, nullable = false, columnDefinition = "char(36)")
    private String bookId;

    @Column(name = "userId", length = 36, nullable = false, columnDefinition = "char(36)")
    private String userId;

    /** WAITING / NOTIFIED / CANCELLED / FULFILLED */
    @Column(name = "status", length = 20)
    private String status;

    @Column(name = "notifyTime")
    private LocalDateTime notifyTime;
}
