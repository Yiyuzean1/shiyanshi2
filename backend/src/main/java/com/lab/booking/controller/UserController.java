package com.lab.booking.controller;

import com.lab.booking.common.ApiResponse;
import com.lab.booking.dto.user.ChangePasswordRequest;
import com.lab.booking.dto.user.UpdateProfileRequest;
import com.lab.booking.dto.user.UserProfileDto;
import com.lab.booking.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;

    @GetMapping("/me")
    public ApiResponse<UserProfileDto> me() {
        return ApiResponse.ok(userService.getCurrentProfile());
    }

    @PutMapping("/me")
    public ApiResponse<Void> updateMe(@RequestBody UpdateProfileRequest request) {
        userService.updateCurrentProfile(request);
        return ApiResponse.ok("资料更新成功", null);
    }

    @PutMapping("/me/password")
    public ApiResponse<Void> changePassword(@Valid @RequestBody ChangePasswordRequest request) {
        userService.changePassword(request);
        return ApiResponse.ok("密码修改成功", null);
    }
}
