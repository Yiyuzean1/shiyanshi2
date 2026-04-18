package com.lab.booking.service;

import com.lab.booking.dto.checkin.CheckinTokenResponse;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public interface CheckinService {
    CheckinTokenResponse createToken(Long reservationId);
    Map<String, Object> readToken(String token);
    void confirm(String token);
    List<Map<String, Object>> listRecords(Long reservationId, LocalDateTime startTime, LocalDateTime endTime);
    Map<String, String> recordInfoQr(Long recordId);
    Map<String, Object> recordInfo(Long recordId);
}
