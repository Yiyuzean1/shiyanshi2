package com.lab.booking.dto.resource;

import java.util.List;
import lombok.Data;

@Data
public class EquipmentSetView {
    private Long id;
    private String name;
    private Long ownerTeacherId;
    private String subject;
    private Long labId;
    private String status;
    private String description;
    private List<Long> equipmentIds;
}
