package com.lab.booking.dto.resource;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class UpdateEquipmentStatusRequest {
    @NotBlank
    private String status;
}
