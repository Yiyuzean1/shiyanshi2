package com.lab.booking.dto.reservation;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ConflictCheckResult {
    private boolean conflict;
    private String message;
}
