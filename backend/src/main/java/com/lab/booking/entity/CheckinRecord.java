package com.lab.booking.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@TableName("checkin_records")
public class CheckinRecord {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long reservationId;
    private Long studentId;
    private LocalDateTime checkinTime;
    private String checkinMethod;
    private String remark;
}
