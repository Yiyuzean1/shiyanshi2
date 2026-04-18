package com.lab.booking.dto.repair;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ProcessRepairRequest {
    @NotBlank
    private String status;
    private String processNote;
}
