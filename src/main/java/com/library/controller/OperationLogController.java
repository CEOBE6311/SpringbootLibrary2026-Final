package com.library.controller;

import com.library.common.ApiResponse;
import com.library.common.AuthContext;
import com.library.common.PageResult;
import com.library.entity.OperationLog;
import com.library.repository.OperationLogRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/logs")
public class OperationLogController {

    private final OperationLogRepository operationLogRepository;

    public OperationLogController(OperationLogRepository operationLogRepository) {
        this.operationLogRepository = operationLogRepository;
    }

    @GetMapping
    public ApiResponse<PageResult<OperationLog>> page(@RequestParam(defaultValue = "1") int page,
                                                      @RequestParam(defaultValue = "10") int size,
                                                      HttpServletRequest request) {
        AuthContext.requireAdmin(request);
        int safePage = Math.max(1, page);
        int safeSize = Math.min(100, Math.max(1, size));
        var result = operationLogRepository.findAllByOrderByCreateTimeDesc(
                PageRequest.of(safePage - 1, safeSize));
        return ApiResponse.ok(PageResult.of(result, log -> log));
    }
}
