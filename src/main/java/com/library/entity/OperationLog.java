package com.library.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "operation_log")
public class OperationLog extends BaseEntity {

    @Column(name = "userId", length = 36, columnDefinition = "char(36)")
    private String userId;

    @Column(name = "userName", length = 50)
    private String userName;

    @Column(name = "action", length = 120)
    private String action;

    @Column(name = "method", length = 10)
    private String method;

    @Column(name = "uri", length = 255)
    private String uri;

    @Column(name = "params", length = 1000)
    private String params;

    @Column(name = "ip", length = 64)
    private String ip;

    @Column(name = "success")
    private boolean success;

    @Column(name = "errorMessage", length = 500)
    private String errorMessage;

    @Column(name = "durationMs")
    private Long durationMs;
}
