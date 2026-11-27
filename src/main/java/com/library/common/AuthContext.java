package com.library.common;

import com.library.config.AuthInterceptor;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

public final class AuthContext {

    private AuthContext() {
    }

    public static SessionUser current(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        SessionUser user = session == null ? null : (SessionUser) session.getAttribute(AuthInterceptor.LOGIN_USER);
        if (user == null) {
            throw new BusinessException(401, 2001, "请先登录");
        }
        return user;
    }

    public static SessionUser requireStaff(HttpServletRequest request) {
        SessionUser user = current(request);
        if (!user.isStaff()) {
            throw new BusinessException(403, 2002, "需要管理员或操作员权限");
        }
        return user;
    }

    public static SessionUser requireAdmin(HttpServletRequest request) {
        SessionUser user = current(request);
        if (!user.isAdmin()) {
            throw new BusinessException(403, 2002, "需要管理员权限");
        }
        return user;
    }
}
