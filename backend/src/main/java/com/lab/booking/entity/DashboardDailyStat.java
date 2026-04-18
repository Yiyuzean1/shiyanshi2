package com.lab.booking.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDate;
import lombok.Data;

@Data
@TableName("dashboard_daily_stats")
public class DashboardDailyStat {
    @TableId(type = IdType.AUTO)
    private Long id;
    private LocalDate statDate;
    private Integer reservationCount;
    private Double equipmentUsageRate;
    private Integer exceptionCount;
    private Double approvalAvgHours;
}
