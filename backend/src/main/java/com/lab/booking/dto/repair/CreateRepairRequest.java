package com.lab.booking.dto.repair;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateRepairRequest {
    @NotNull
    private Long equipmentId;
    @NotBlank
    private String description;
    private String imageUrl;
}
