package com.lab.booking.dto.reservation;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import lombok.Data;

@Data
public class ReservationView {
    private Long id;
    private Long studentId;
    private String studentName;
    private String reservationType;
    private Long labId;
    private String labName;
    private Long equipmentSetId;
    private LocalDate reservationDate;
    private Integer startSlot;
    private Integer endSlot;
    private String status;
    private String reason;
    private List<Long> equipmentIds;
    private LocalDateTime createdAt;
}
