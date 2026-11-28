package com.library.controller;

import com.library.common.ApiResponse;
import com.library.common.AuthContext;
import com.library.common.PageResult;
import com.library.dto.UserDto;
import com.library.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public ApiResponse<PageResult<UserDto>> page(@RequestParam(required = false) String keyword,
                                                  @RequestParam(required = false) String role,
                                                  @RequestParam(required = false) String major,
                                                  @RequestParam(defaultValue = "1") int page,
                                                  @RequestParam(defaultValue = "10") int size,
                                                  HttpServletRequest request) {
        AuthContext.requireAdmin(request);
        return ApiResponse.ok(userService.page(keyword, role, major, page, size));
    }

    @GetMapping("/{id}")
    public ApiResponse<UserDto> detail(@PathVariable String id, HttpServletRequest request) {
        AuthContext.requireAdmin(request);
        return ApiResponse.ok(userService.detail(id));
    }
}
