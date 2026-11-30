package com.library.dto;

import com.library.entity.Notification;

import java.time.LocalDateTime;

public record NotificationDto(
        String id,
        String title,
        String content,
        String type,
        boolean isRead,
        String reservationId,
        LocalDateTime createTime
) {
    public static NotificationDto from(Notification n) {
        return new NotificationDto(n.getId(), n.getTitle(), n.getContent(), n.getType(),
                n.isRead(), n.getReservationId(), n.getCreateTime());
    }
}
