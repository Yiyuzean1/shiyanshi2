package com.lab.booking.controller;

import com.lab.booking.common.ApiResponse;
import com.lab.booking.dto.repair.CreateRepairRequest;
import com.lab.booking.dto.repair.ProcessRepairRequest;
import com.lab.booking.entity.RepairOrder;
import com.lab.booking.service.RepairService;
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
@RequestMapping("/api/repairs")
@RequiredArgsConstructor
public class RepairController {
    private final RepairService repairService;

    @PostMapping
    public ApiResponse<RepairOrder> create(@Valid @RequestBody CreateRepairRequest request) {
        return ApiResponse.ok(repairService.create(request));
    }

    @GetMapping
    public ApiResponse<List<RepairOrder>> list(@RequestParam(required = false) String status) {
        return ApiResponse.ok(repairService.listAll(status));
    }

    @PutMapping("/{id}/process")
    @PreAuthorize("hasRole('TEACHER') or hasRole('ADMIN')")
    public ApiResponse<Void> process(@PathVariable Long id, @Valid @RequestBody ProcessRepairRequest request) {
        repairService.process(id, request);
        return ApiResponse.ok("处理成功", null);
    }
}
