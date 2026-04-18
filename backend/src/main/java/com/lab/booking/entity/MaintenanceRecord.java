package com.lab.booking.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@TableName("maintenance_records")
public class MaintenanceRecord {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long equipmentId;
    private Long maintainerId;
    private LocalDate maintenanceDate;
    private LocalDate nextMaintenanceDate;
    private String content;
    private String status;
    private LocalDateTime createdAt;
}
