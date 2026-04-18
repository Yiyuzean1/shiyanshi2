package com.lab.booking.controller;

import com.lab.booking.common.ApiResponse;
import com.lab.booking.dto.reservation.ApproveReservationRequest;
import com.lab.booking.dto.reservation.ConflictCheckResult;
import com.lab.booking.dto.reservation.CreateReservationRequest;
import com.lab.booking.dto.reservation.ReservationView;
import com.lab.booking.service.ReservationService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/reservations")
@RequiredArgsConstructor
public class ReservationController {
    private final ReservationService reservationService;

    @PostMapping
    @PreAuthorize("hasRole('STUDENT') or hasRole('TEACHER') or hasRole('ADMIN')")
    public ApiResponse<ReservationView> create(@Valid @RequestBody CreateReservationRequest request) {
        return ApiResponse.ok(reservationService.create(request));
    }

    @PostMapping("/conflict-check")
    @PreAuthorize("hasRole('STUDENT') or hasRole('TEACHER') or hasRole('ADMIN')")
    public ApiResponse<ConflictCheckResult> conflictCheck(@Valid @RequestBody CreateReservationRequest request) {
        return ApiResponse.ok(reservationService.checkConflict(request));
    }

    @GetMapping("/mine")
    @PreAuthorize("hasRole('STUDENT') or hasRole('TEACHER') or hasRole('ADMIN')")
    public ApiResponse<List<ReservationView>> mine() {
        return ApiResponse.ok(reservationService.listMine());
    }

    @PostMapping("/{id}/cancel")
    @PreAuthorize("hasRole('STUDENT') or hasRole('TEACHER') or hasRole('ADMIN')")
    public ApiResponse<Void> cancel(@PathVariable Long id) {
        reservationService.cancel(id);
        return ApiResponse.ok("取消成功", null);
    }

    @GetMapping("/pending/l1")
    @PreAuthorize("hasRole('TEACHER')")
    public ApiResponse<List<ReservationView>> pendingL1() {
        return ApiResponse.ok(reservationService.listPendingL1());
    }

    @GetMapping("/pending/l2")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<List<ReservationView>> pendingL2() {
        return ApiResponse.ok(reservationService.listPendingL2());
    }

    @PutMapping("/{id}/approve-l1")
    @PreAuthorize("hasRole('TEACHER')")
    public ApiResponse<Void> approveL1(@PathVariable Long id, @Valid @RequestBody ApproveReservationRequest request) {
        reservationService.approveL1(id, request);
        return ApiResponse.ok("初审完成", null);
    }

    @PutMapping("/{id}/approve-l2")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Void> approveL2(@PathVariable Long id, @Valid @RequestBody ApproveReservationRequest request) {
        reservationService.approveL2(id, request);
        return ApiResponse.ok("终审完成", null);
    }

    @GetMapping("/kanban")
    @PreAuthorize("hasRole('TEACHER') or hasRole('ADMIN')")
    public ApiResponse<Map<String, List<ReservationView>>> kanban() {
        return ApiResponse.ok(reservationService.kanban());
    }

    @GetMapping("/all")
    @PreAuthorize("hasRole('ADMIN') or hasRole('TEACHER')")
    public ApiResponse<List<ReservationView>> all() {
        return ApiResponse.ok(reservationService.listAll());
    }
}
