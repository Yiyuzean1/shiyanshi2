package com.lab.booking.dto.checkin;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateCheckinTokenRequest {
    @NotNull(message = "reservationId 不能为空")
    private Long reservationId;
}
