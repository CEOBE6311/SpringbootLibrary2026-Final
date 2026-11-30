package com.library.controller;

import com.library.common.ApiResponse;
import com.library.common.AuthContext;
import com.library.dto.ReservationDto;
import com.library.dto.ReservationRequest;
import com.library.service.ReservationService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reservations")
public class ReservationController {

    private final ReservationService reservationService;

    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @PostMapping
    public ApiResponse<ReservationDto> create(@RequestBody ReservationRequest body, HttpServletRequest request) {
        var user = AuthContext.current(request);
        return ApiResponse.ok("预约成功，有可借副本时会通知你", reservationService.create(user.id(), body.bookId()));
    }

    @GetMapping("/mine")
    public ApiResponse<List<ReservationDto>> mine(HttpServletRequest request) {
        return ApiResponse.ok(reservationService.mine(AuthContext.current(request).id()));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> cancel(@PathVariable String id, HttpServletRequest request) {
        reservationService.cancel(AuthContext.current(request).id(), id);
        return ApiResponse.ok("已取消预约", null);
    }
}
