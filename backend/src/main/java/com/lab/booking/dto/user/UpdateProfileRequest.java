package com.lab.booking.dto.user;

import java.time.LocalDate;
import lombok.Data;

@Data
public class UpdateProfileRequest {
    private String subject;
    private String phone;
    private String address;
    private String gender;
    private LocalDate birthday;
    private String avatarUrl;
}
