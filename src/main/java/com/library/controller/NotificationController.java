package com.library.controller;

import com.library.common.ApiResponse;
import com.library.common.AuthContext;
import com.library.dto.NotificationDto;
import com.library.service.NotificationService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping
    public ApiResponse<List<NotificationDto>> list(HttpServletRequest request) {
        return ApiResponse.ok(notificationService.list(AuthContext.current(request).id()));
    }

    @GetMapping("/unread-count")
    public ApiResponse<Long> unread(HttpServletRequest request) {
        return ApiResponse.ok(notificationService.unread(AuthContext.current(request).id()));
    }

    @PostMapping("/{id}/read")
    public ApiResponse<Void> read(@PathVariable String id, HttpServletRequest request) {
        notificationService.markRead(AuthContext.current(request).id(), id);
        return ApiResponse.ok("已读", null);
    }

    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter stream(HttpServletRequest request) {
        return notificationService.stream(AuthContext.current(request).id());
    }
}
