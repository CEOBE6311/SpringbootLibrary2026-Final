package com.library.common;

import java.io.Serializable;

public record SessionUser(String id, String name, String role) implements Serializable {
    public boolean isAdmin() {
        return "管理员".equals(role);
    }

    public boolean isStaff() {
        return "管理员".equals(role) || "操作员".equals(role);
    }
}
