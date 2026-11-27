package com.library.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "user")
public class User extends BaseEntity {

    @Column(name = "name")
    private String name;

    @Column(name = "password")
    private String password;

    @Column(name = "phone")
    private String phone;

    /** 管理员 / 操作员 / 学生 / 教师 */
    @Column(name = "role")
    private String role;

    @Column(name = "major")
    private String major;

    @Column(name = "loginTime")
    private LocalDateTime loginTime;

    @Column(name = "permissionLevel")
    private Integer permissionLevel;

    @Column(name = "entryTime")
    private LocalDate entryTime;

    @Column(name = "duty")
    private String duty;

    @Column(name = "area")
    private String area;

    @Column(name = "grade")
    private String grade;

    @Column(name = "college")
    private String college;

    @Column(name = "title")
    private String title;
}
