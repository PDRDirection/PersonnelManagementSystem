package com.example.pms.controller;

import com.example.pms.common.Result;
import com.example.pms.service.SelfAttendanceService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/attendance/self")
public class SelfAttendanceController {

    private final SelfAttendanceService selfAttendanceService;

    public SelfAttendanceController(SelfAttendanceService selfAttendanceService) {
        this.selfAttendanceService = selfAttendanceService;
    }

    @GetMapping("/today")
    public Result<?> today(HttpServletRequest request) {
        return Result.ok(selfAttendanceService.today(userId(request)));
    }

    @PostMapping("/check-in")
    public Result<?> checkIn(HttpServletRequest request) {
        return Result.ok(selfAttendanceService.checkIn(userId(request)));
    }

    @PostMapping("/check-out")
    public Result<?> checkOut(HttpServletRequest request) {
        return Result.ok(selfAttendanceService.checkOut(userId(request)));
    }

    @GetMapping("/history")
    public Result<?> history(HttpServletRequest request) {
        return Result.ok(selfAttendanceService.history(userId(request)));
    }

    private Long userId(HttpServletRequest request) {
        return (Long) request.getAttribute("userId");
    }
}
