package com.library.controller;

import com.library.common.ApiResponse;
import com.library.common.AuthContext;
import com.library.dto.StatItem;
import com.library.service.StatsService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/stats")
public class StatsController {

    private final StatsService statsService;

    public StatsController(StatsService statsService) {
        this.statsService = statsService;
    }

    @GetMapping("/by-type")
    public ApiResponse<List<StatItem>> byType(HttpServletRequest request) {
        AuthContext.requireAdmin(request);
        return ApiResponse.ok(statsService.byType());
    }

    @GetMapping("/by-major")
    public ApiResponse<List<StatItem>> byMajor(HttpServletRequest request) {
        AuthContext.requireAdmin(request);
        return ApiResponse.ok(statsService.byMajor());
    }
}
