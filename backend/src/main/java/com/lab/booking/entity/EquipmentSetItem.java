package com.lab.booking.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("equipment_set_items")
public class EquipmentSetItem {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long setId;
    private Long equipmentId;
}
