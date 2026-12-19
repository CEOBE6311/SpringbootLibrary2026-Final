# SpringbootLibrary2026 数据库 E-R 图

![ER 图](ER图.png)

```mermaid
erDiagram
    USER ||--o{ LOAN : "userId"
    USER ||--o{ RESERVATION : "userId"
    USER ||--o{ NOTIFICATION : "userId"
    USER ||--o{ AI_CHAT_MESSAGE : "userId"
    USER ||..o{ OPERATION_LOG : "userId (logical)"
    BOOK ||--o{ BOOKCOPY : "bookId"
    BOOK ||--o{ BOOK_IMAGE : "bookId"
    BOOK ||--o{ RESERVATION : "bookId"
    BOOKCOPY ||--o{ LOAN : "bookCopyId"
    RESERVATION ||--o{ NOTIFICATION : "reservationId"

    USER {
        char(36) id PK
        varchar name
        varchar password
        varchar phone
        varchar role
        varchar major
        datetime loginTime
    }
    BOOK {
        char(36) id PK
        varchar title
        varchar author
        varchar type
        varchar publisher
        int days
        decimal price
        int stock
        varchar status
        varchar location
        varchar tags
    }
    BOOKCOPY {
        char(36) id PK
        char(36) bookId FK
        bit isBorrowed
    }
    LOAN {
        char(36) id PK
        char(36) bookCopyId FK
        char(36) userId FK
        datetime borrowDate
        datetime dueDate
        datetime returnDate
        varchar status
    }
    BOOK_IMAGE {
        char(36) id PK
        char(36) bookId FK
        varchar fileName
        varchar url
        int sortOrder
    }
    RESERVATION {
        char(36) id PK
        char(36) bookId FK
        char(36) userId FK
        varchar status
        datetime notifyTime
    }
    NOTIFICATION {
        char(36) id PK
        char(36) userId FK
        varchar title
        varchar content
        varchar type
        bit isRead
        char(36) reservationId FK
    }
    AI_CHAT_MESSAGE {
        char(36) id PK
        char(36) userId FK
        varchar sessionId
        varchar role
        text content
        text sources
    }
    OPERATION_LOG {
        char(36) id PK
        char(36) userId
        varchar userName
        varchar action
        varchar method
        varchar uri
        varchar params
        varchar ip
        bit success
        varchar errorMessage
        bigint durationMs
    }
```

## 关系说明

| 关系 | 基数 | 外键 |
|---|---|---|
| 用户 → 借阅 | 1:N | `loan.userId` |
| 用户 → 预约 | 1:N | `reservation.userId` |
| 用户 → 消息 | 1:N | `notification.userId` |
| 用户 → AI 对话 | 1:N | `ai_chat_message.userId` |
| 图书 → 副本 | 1:N | `bookcopy.bookId` |
| 图书 → 图片 | 1:N | `book_image.bookId` |
| 图书 → 预约 | 1:N | `reservation.bookId` |
| 副本 → 借阅 | 1:N | `loan.bookCopyId` |
| 预约 → 消息 | 1:N | `notification.reservationId` |
| 用户 → 操作日志 | 1:N | `operation_log.userId`（逻辑引用） |

> 图中 `FK` / `REF` 表示业务层面的逻辑外键字段；JPA 实体使用 `String` 保存关联 id，未额外建立数据库物理外键约束。`bookcopy` 为实际表名（历史命名）。
>
> 另：`createTime`、`updateTime` 由 `BaseEntity` 统一维护，E-R 图仅展示业务关键字段。
