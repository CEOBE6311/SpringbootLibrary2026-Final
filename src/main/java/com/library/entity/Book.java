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

    /** 馆藏位置：楼层-区域-书架，例如 2F-A区-03架 */
    @Column(name = "location", length = 100)
    private String location;

    /** AI 生成的标签，逗号分隔 */
    @Column(name = "tags", length = 500)
    private String tags;

    /** 预留向量字段，当前版本以全量图书记录交给大模型排序 */
    @Column(name = "embedding", columnDefinition = "TEXT")
    private String embedding;
}
