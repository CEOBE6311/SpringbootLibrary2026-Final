package com.library.controller;

import com.library.common.ApiResponse;
import com.library.common.AuthContext;
import com.library.common.SessionUser;
import com.library.config.AuthInterceptor;
import com.library.dto.LoginRequest;
import com.library.dto.RegisterRequest;
import com.library.dto.UserDto;
import com.library.entity.User;
import com.library.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ApiResponse<Map<String, Object>> login(@Valid @RequestBody LoginRequest request,
                                                  HttpServletRequest httpRequest) {
        User user = authService.login(request);
        SessionUser sessionUser = authService.toSession(user);
        HttpSession session = httpRequest.getSession(true);
        session.setAttribute(AuthInterceptor.LOGIN_USER, sessionUser);
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("user", UserDto.from(user));
        data.put("role", user.getRole());
        return ApiResponse.ok("登录成功", data);
    }

    @PostMapping("/register")
    public ApiResponse<UserDto> register(@RequestBody RegisterRequest request) {
        return ApiResponse.ok("注册成功", authService.register(request));
    }

    @PostMapping("/logout")
    public ApiResponse<Void> logout(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        return ApiResponse.ok("已退出", null);
    }

    @GetMapping("/me")
    public ApiResponse<Map<String, Object>> me(HttpServletRequest request) {
        SessionUser sessionUser = AuthContext.current(request);
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("user", authService.me(sessionUser));
        data.put("role", sessionUser.role());
        return ApiResponse.ok(data);
    }
}
