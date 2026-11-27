package com.library.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "notification")
public class Notification extends BaseEntity {

    @Column(name = "userId", length = 36, nullable = false, columnDefinition = "char(36)")
    private String userId;

    @Column(name = "title", length = 100)
    private String title;

    @Column(name = "content", length = 500)
    private String content;

    /** RESERVATION / SYSTEM */
    @Column(name = "type", length = 20)
    private String type;

    @Column(name = "isRead")
    private boolean isRead;

    @Column(name = "reservationId", length = 36, columnDefinition = "char(36)")
    private String reservationId;
}
