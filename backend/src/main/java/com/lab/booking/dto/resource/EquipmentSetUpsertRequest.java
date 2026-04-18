package com.lab.booking.dto.resource;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import lombok.Data;

@Data
public class EquipmentSetUpsertRequest {
    private Long id;
    @NotBlank
    private String name;
    @NotNull
    private Long labId;
    private String status;
    private String description;
    private List<Long> equipmentIds;
}
