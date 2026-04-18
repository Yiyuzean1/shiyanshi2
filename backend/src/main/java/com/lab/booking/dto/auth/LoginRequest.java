package com.lab.booking.dto.auth;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class LoginRequest {
    @NotBlank(message = "学号/工号不能为空")
    private String accountNo;
    @NotBlank(message = "密码不能为空")
    private String password;
}
