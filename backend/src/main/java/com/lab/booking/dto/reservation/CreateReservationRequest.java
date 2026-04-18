package com.lab.booking.dto.reservation;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.List;
import lombok.Data;

@Data
public class CreateReservationRequest {
    @NotBlank(message = "预约类型不能为空")
    private String reservationType;
    private Long labId;
    @NotNull(message = "预约日期不能为空")
    private LocalDate reservationDate;
    @NotNull(message = "开始时段不能为空")
    @Min(value = 1)
    @Max(value = 12)
    private Integer startSlot;
    @NotNull(message = "结束时段不能为空")
    @Min(value = 2)
    @Max(value = 12)
    private Integer endSlot;
    private String reason;
    private Long equipmentSetId;
    private List<Long> equipmentIds;
}
