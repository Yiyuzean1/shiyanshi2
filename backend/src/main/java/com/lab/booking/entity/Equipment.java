package com.lab.booking.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("equipments")
public class Equipment {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String name;
    private String code;
    private Long ownerTeacherId;
    private String subject;
    private Long labId;
    private String type;
    private String status;
    private Boolean isSet;
    private String setName;
    private String description;
    private String imageUrl;
}
