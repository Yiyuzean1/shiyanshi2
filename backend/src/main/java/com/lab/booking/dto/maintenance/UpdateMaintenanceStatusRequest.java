package com.lab.booking.dto.maintenance;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class UpdateMaintenanceStatusRequest {
    @NotBlank
    private String status;
}
