package com.lab.booking.dto.reservation;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ApproveReservationRequest {
    @NotNull
    private Boolean approved;
    private String comment;
}
