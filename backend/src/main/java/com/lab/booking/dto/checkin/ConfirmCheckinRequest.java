package com.lab.booking.dto.checkin;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ConfirmCheckinRequest {
    @NotBlank
    private String token;
}
