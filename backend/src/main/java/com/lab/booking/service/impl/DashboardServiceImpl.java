package com.lab.booking.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.lab.booking.dto.notification.DashboardStatsDto;
import com.lab.booking.entity.DashboardDailyStat;
import com.lab.booking.entity.Reservation;
import com.lab.booking.mapper.DashboardDailyStatMapper;
import com.lab.booking.mapper.ReservationMapper;
import com.lab.booking.service.DashboardService;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {

    private final DashboardDailyStatMapper dashboardDailyStatMapper;
    private final ReservationMapper reservationMapper;

    @Override
    public DashboardStatsDto getStats() {
        LocalDate end = LocalDate.now();
        LocalDate start = end.minusDays(6);
        List<DashboardDailyStat> stats = dashboardDailyStatMapper.selectList(new LambdaQueryWrapper<DashboardDailyStat>()
            .between(DashboardDailyStat::getStatDate, start, end)
            .orderByAsc(DashboardDailyStat::getStatDate));

        List<String> dates = new ArrayList<>();
        List<Integer> reservationCounts = new ArrayList<>();
        List<Double> equipmentUsageRates = new ArrayList<>();
        List<Integer> exceptionCounts = new ArrayList<>();
        List<Double> approvalAvgHours = new ArrayList<>();

        for (int i = 0; i < 7; i++) {
            LocalDate day = start.plusDays(i);
            DashboardDailyStat stat = stats.stream()
                .filter(s -> day.equals(s.getStatDate()))
                .findFirst()
                .orElseGet(() -> buildFallback(day));
            dates.add(day.toString());
            reservationCounts.add(stat.getReservationCount());
            equipmentUsageRates.add(stat.getEquipmentUsageRate());
            exceptionCounts.add(stat.getExceptionCount());
            approvalAvgHours.add(stat.getApprovalAvgHours());
        }

        return DashboardStatsDto.builder()
            .dates(dates)
            .reservationCounts(reservationCounts)
            .equipmentUsageRates(equipmentUsageRates)
            .exceptionCounts(exceptionCounts)
            .approvalAvgHours(approvalAvgHours)
            .build();
    }

    private DashboardDailyStat buildFallback(LocalDate day) {
        int cnt = Math.toIntExact(reservationMapper.selectCount(new LambdaQueryWrapper<Reservation>()
            .eq(Reservation::getReservationDate, day)));
        DashboardDailyStat stat = new DashboardDailyStat();
        stat.setStatDate(day);
        stat.setReservationCount(cnt);
        stat.setEquipmentUsageRate(Math.min(100.0, cnt * 6.5));
        stat.setExceptionCount(Math.max(0, cnt / 3));
        stat.setApprovalAvgHours(Math.max(0.5, 4.0 - cnt * 0.1));
        return stat;
    }
}
