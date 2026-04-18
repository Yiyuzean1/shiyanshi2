package com.lab.booking.dto.maintenance;

import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.Data;

@Data
public class MaintenanceView {
    private Long id;
    private Long equipmentId;
    private String equipmentName;
    private Long maintainerId;
    private String maintainerName;
    private LocalDate maintenanceDate;
    private LocalDate nextMaintenanceDate;
    private String content;
    private String status;
    private LocalDateTime createdAt;
}
