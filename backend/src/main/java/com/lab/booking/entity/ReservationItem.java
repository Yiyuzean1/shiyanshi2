package com.lab.booking.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("reservation_items")
public class ReservationItem {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long reservationId;
    private Long equipmentId;
}
