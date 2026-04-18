package com.lab.booking.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@TableName("repair_orders")
public class RepairOrder {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long reporterId;
    private Long equipmentId;
    private String description;
    private String imageUrl;
    private String status;
    private Long processorId;
    private String processNote;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
