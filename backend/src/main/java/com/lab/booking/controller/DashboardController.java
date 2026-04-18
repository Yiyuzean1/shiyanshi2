package com.lab.booking.controller;

import com.lab.booking.common.ApiResponse;
import com.lab.booking.dto.notification.DashboardStatsDto;
import com.lab.booking.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping("/stats")
    @PreAuthorize("hasRole('ADMIN') or hasRole('TEACHER')")
    public ApiResponse<DashboardStatsDto> stats() {
        return ApiResponse.ok(dashboardService.getStats());
    }
}
