package com.lab.booking.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@TableName("checkin_tokens")
public class CheckinToken {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long reservationId;
    private Long studentId;
    private String token;
    private LocalDateTime expireAt;
    private Boolean used;
    private LocalDateTime createdAt;
}
