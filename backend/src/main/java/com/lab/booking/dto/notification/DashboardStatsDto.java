package com.lab.booking.dto.notification;

import java.util.List;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class DashboardStatsDto {
    private List<String> dates;
    private List<Integer> reservationCounts;
    private List<Double> equipmentUsageRates;
    private List<Integer> exceptionCounts;
    private List<Double> approvalAvgHours;
}
