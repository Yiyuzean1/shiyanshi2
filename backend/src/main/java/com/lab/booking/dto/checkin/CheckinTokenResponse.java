package com.lab.booking.dto.checkin;

import java.time.LocalDateTime;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class CheckinTokenResponse {
    private String token;
    private LocalDateTime expireAt;
    private String qrBase64;
    private String qrLink;
}
