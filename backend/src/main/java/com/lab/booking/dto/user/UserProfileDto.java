package com.lab.booking.dto.user;

import java.time.LocalDate;
import lombok.Data;

@Data
public class UserProfileDto {
    private Long userId;
    private String accountNo;
    private String username;
    private String role;
    private String subject;
    private String phone;
    private String address;
    private String gender;
    private LocalDate birthday;
    private String avatarUrl;
}
