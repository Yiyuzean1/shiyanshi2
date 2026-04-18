package com.lab.booking.controller;

import com.lab.booking.common.ApiResponse;
import com.lab.booking.dto.resource.EquipmentSetUpsertRequest;
import com.lab.booking.dto.resource.EquipmentSetView;
import com.lab.booking.dto.resource.LabAvailabilityView;
import com.lab.booking.dto.resource.UpdateEquipmentStatusRequest;
import com.lab.booking.entity.Equipment;
import com.lab.booking.entity.Lab;
import com.lab.booking.service.ResourceService;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ResourceController {
    private final ResourceService resourceService;

    @GetMapping("/labs")
    public ApiResponse<List<Lab>> labs() {
        return ApiResponse.ok(resourceService.listLabs());
    }

    @GetMapping("/labs/availability")
    @PreAuthorize("hasRole('TEACHER')")
    public ApiResponse<List<LabAvailabilityView>> labAvailability(@RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate date,
                                                                  @RequestParam Integer startSlot,
                                                                  @RequestParam Integer endSlot) {
        return ApiResponse.ok(resourceService.labAvailability(date, startSlot, endSlot));
    }

    @GetMapping("/equipments")
    public ApiResponse<List<Equipment>> equipments(@RequestParam(required = false) Long labId,
                                                   @RequestParam(required = false) String keyword) {
        return ApiResponse.ok(resourceService.listEquipments(labId, keyword));
    }

    @GetMapping("/equipment-sets")
    public ApiResponse<List<EquipmentSetView>> equipmentSets(@RequestParam(required = false) Long labId) {
        return ApiResponse.ok(resourceService.listEquipmentSets(labId));
    }

    @PostMapping("/admin/labs")
    @PreAuthorize("hasRole('ADMIN') or hasRole('TEACHER')")
    public ApiResponse<Lab> saveLab(@RequestBody Lab lab) {
        return ApiResponse.ok(resourceService.saveLab(lab));
    }

    @DeleteMapping("/admin/labs/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Void> deleteLab(@PathVariable Long id) {
        resourceService.deleteLab(id);
        return ApiResponse.ok("删除成功", null);
    }

    @PostMapping("/admin/equipments")
    @PreAuthorize("hasRole('ADMIN') or hasRole('TEACHER')")
    public ApiResponse<Equipment> saveEquipment(@RequestBody Equipment equipment) {
        return ApiResponse.ok(resourceService.saveEquipment(equipment));
    }

    @PostMapping("/admin/equipment-sets")
    @PreAuthorize("hasRole('ADMIN') or hasRole('TEACHER')")
    public ApiResponse<EquipmentSetView> saveEquipmentSet(@Valid @RequestBody EquipmentSetUpsertRequest request) {
        return ApiResponse.ok(resourceService.saveEquipmentSet(request));
    }

    @PostMapping("/admin/equipments/{id}/status")
    @PreAuthorize("hasRole('ADMIN') or hasRole('TEACHER')")
    public ApiResponse<Void> updateEquipmentStatus(@PathVariable Long id, @Valid @RequestBody UpdateEquipmentStatusRequest request) {
        resourceService.updateEquipmentStatus(id, request.getStatus());
        return ApiResponse.ok("设备状态更新成功", null);
    }

    @DeleteMapping("/admin/equipments/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Void> deleteEquipment(@PathVariable Long id) {
        resourceService.deleteEquipment(id);
        return ApiResponse.ok("删除成功", null);
    }

    @DeleteMapping("/admin/equipment-sets/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Void> deleteEquipmentSet(@PathVariable Long id) {
        resourceService.deleteEquipmentSet(id);
        return ApiResponse.ok("删除成功", null);
    }
}
