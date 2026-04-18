package com.lab.booking.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("equipment_sets")
public class EquipmentSet {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String name;
    private Long ownerTeacherId;
    private String subject;
    private Long labId;
    private String status;
    private String description;
}
