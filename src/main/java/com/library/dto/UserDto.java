package com.library.dto;

import com.library.entity.User;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record UserDto(
        String id,
        String name,
        String role,
        String phone,
        String major,
        LocalDateTime createTime,
        LocalDateTime loginTime,
        Integer permissionLevel,
        LocalDate entryTime,
        String area,
        String duty,
        String grade,
        String college,
        String title
) {
    public static UserDto from(User user) {
        return new UserDto(user.getId(), user.getName(), user.getRole(), user.getPhone(), user.getMajor(),
                user.getCreateTime(), user.getLoginTime(), user.getPermissionLevel(), user.getEntryTime(),
                user.getArea(), user.getDuty(), user.getGrade(), user.getCollege(), user.getTitle());
    }
}
