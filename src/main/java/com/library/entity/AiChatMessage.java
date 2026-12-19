package com.library.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "ai_chat_message")
public class AiChatMessage extends BaseEntity {

    @Column(name = "sessionId", length = 80)
    private String sessionId;

    @Column(name = "userId", length = 36, columnDefinition = "char(36)")
    private String userId;

    @Column(name = "role", length = 16)
    private String role;

    @Column(name = "content", columnDefinition = "TEXT")
    private String content;

    /** JSON 数组：规则/图书来源 */
    @Column(name = "sources", columnDefinition = "TEXT")
    private String sources;
}
