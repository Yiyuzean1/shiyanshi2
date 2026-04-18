package com.lab.booking.dto.auth;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class RegisterRequest {
    @NotBlank(message = "学号/工号不能为空")
    @Pattern(regexp = "^\\d{10,12}$", message = "学号/工号格式不正确")
    private String accountNo;

    @NotBlank(message = "姓名不能为空")
    private String username;

    @NotBlank(message = "密码不能为空")
    @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d).{6,20}$", message = "密码需6-20位且包含字母和数字")
    private String password;

    @NotBlank(message = "角色不能为空")
    private String role;

    private String subject;
}
