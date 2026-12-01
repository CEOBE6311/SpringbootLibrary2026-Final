package com.library.controller;

import com.library.common.ApiResponse;
import com.library.common.AuthContext;
import com.library.common.PageResult;
import com.library.dto.BorrowRequest;
import com.library.dto.LoanDto;
import com.library.dto.ReturnRequest;
import com.library.service.LoanService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/loans")
public class LoanController {

    private final LoanService loanService;

    public LoanController(LoanService loanService) {
        this.loanService = loanService;
    }

    @GetMapping("/mine")
    public ApiResponse<PageResult<LoanDto>> mine(@RequestParam(required = false) String scope,
                                                  @RequestParam(required = false)
                                                  @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
                                                  @RequestParam(required = false)
                                                  @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end,
                                                  @RequestParam(defaultValue = "1") int page,
                                                  @RequestParam(defaultValue = "10") int size,
                                                  HttpServletRequest request) {
        var user = AuthContext.current(request);
        return ApiResponse.ok(loanService.mine(user.id(), scope,
                start == null ? null : start.atStartOfDay(),
                end == null ? null : end.atTime(23, 59, 59), page, size));
    }

    @PostMapping
    public ApiResponse<LoanDto> borrow(@RequestBody BorrowRequest body, HttpServletRequest request) {
        var user = AuthContext.current(request);
        return ApiResponse.ok("借阅成功", loanService.borrow(user.id(), body.bookId()));
    }

    @PostMapping("/return")
    public ApiResponse<Void> returnBook(@RequestBody ReturnRequest body, HttpServletRequest request) {
        var user = AuthContext.current(request);
        loanService.returnBook(user.id(), body.copyId());
        return ApiResponse.ok("归还成功", null);
    }

    @GetMapping
    public ApiResponse<PageResult<LoanDto>> search(@RequestParam(required = false) String keyword,
                                                    @RequestParam(defaultValue = "false") boolean overdue,
                                                    @RequestParam(required = false)
                                                    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
                                                    @RequestParam(required = false)
                                                    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end,
                                                    @RequestParam(defaultValue = "1") int page,
                                                    @RequestParam(defaultValue = "10") int size,
                                                    HttpServletRequest request) {
        AuthContext.requireStaff(request);
        return ApiResponse.ok(loanService.search(keyword, overdue,
                start == null ? null : start.atStartOfDay(),
                end == null ? null : end.atTime(23, 59, 59), page, size));
    }
}
