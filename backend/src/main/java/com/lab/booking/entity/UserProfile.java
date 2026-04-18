package com.lab.booking.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDate;
import lombok.Data;

@Data
@TableName("user_profile")
public class UserProfile {
    @TableId
    private Long userId;
    private String subject;
    private String phone;
    private String address;
    private String gender;
    private LocalDate birthday;
    private String avatarUrl;
}
