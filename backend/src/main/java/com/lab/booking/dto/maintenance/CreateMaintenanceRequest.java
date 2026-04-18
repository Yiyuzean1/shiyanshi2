package com.lab.booking.dto.maintenance;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import lombok.Data;

@Data
public class CreateMaintenanceRequest {
    @NotNull
    private Long equipmentId;
    @NotNull
    private LocalDate maintenanceDate;
    private LocalDate nextMaintenanceDate;
    @NotBlank
    private String content;
    private String status;
}
