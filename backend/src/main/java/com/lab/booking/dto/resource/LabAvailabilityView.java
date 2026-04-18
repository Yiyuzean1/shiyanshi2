package com.lab.booking.dto.resource;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class LabAvailabilityView {
    private Long labId;
    private String labName;
    private String location;
    private String subject;
    private boolean occupied;
    private Long reservationId;
    private String reserverName;
}
