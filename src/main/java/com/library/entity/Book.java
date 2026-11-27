package com.library.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "book")
public class Book extends BaseEntity {

    @Column(name = "title", length = 30)
    private String title;

    @Column(name = "author", length = 30)
    private String author;

    @Column(name = "type", length = 10)
    private String type;

    @Column(name = "publisher", length = 20)
    private String publisher;

    @Column(name = "days")
    private Integer days;

    @Column(name = "price")
    private Double price;

    /** 可借库存 */
    @Column(name = "stock")
    private Integer stock;

    /** 正常 / 已废弃 */
    @Column(name = "status", length = 5)
    private String status;

    @Column(name = "introduction", length = 512)
    private String introduction;
}
