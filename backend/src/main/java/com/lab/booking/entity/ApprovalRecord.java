package com.lab.booking.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@TableName("approval_records")
public class ApprovalRecord {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long reservationId;
    private Integer level;
    private Long approverId;
    private String action;
    private String comment;
    private LocalDateTime createdAt;
}
