package com.lab.booking.controller;

import com.lab.booking.common.ApiResponse;
import com.lab.booking.dto.maintenance.CreateMaintenanceRequest;
import com.lab.booking.dto.maintenance.MaintenanceView;
import com.lab.booking.dto.maintenance.UpdateMaintenanceStatusRequest;
import com.lab.booking.service.MaintenanceService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/maintenances")
@RequiredArgsConstructor
public class MaintenanceController {

    private final MaintenanceService maintenanceService;

    @GetMapping
    @PreAuthorize("hasRole('TEACHER') or hasRole('ADMIN')")
    public ApiResponse<List<MaintenanceView>> list(@RequestParam(required = false) Long equipmentId,
                                                   @RequestParam(required = false) String status) {
        return ApiResponse.ok(maintenanceService.list(equipmentId, status));
    }

    @PostMapping
    @PreAuthorize("hasRole('TEACHER') or hasRole('ADMIN')")
    public ApiResponse<MaintenanceView> create(@Valid @RequestBody CreateMaintenanceRequest request) {
        return ApiResponse.ok(maintenanceService.create(request));
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('TEACHER') or hasRole('ADMIN')")
    public ApiResponse<Void> updateStatus(@PathVariable Long id, @Valid @RequestBody UpdateMaintenanceStatusRequest request) {
        maintenanceService.updateStatus(id, request.getStatus());
        return ApiResponse.ok("更新成功", null);
    }
}
