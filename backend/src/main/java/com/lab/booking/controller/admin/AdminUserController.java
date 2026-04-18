package com.lab.booking.controller.admin;

import com.lab.booking.common.ApiResponse;
import com.lab.booking.entity.User;
import com.lab.booking.service.UserService;
import java.util.List;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/users")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminUserController {
    private final UserService userService;

    @GetMapping
    public ApiResponse<List<User>> list(@RequestParam(required = false) String role) {
        return ApiResponse.ok(userService.listUsers(role));
    }

    @PutMapping("/{id}/status")
    public ApiResponse<Void> updateStatus(@PathVariable Long id, @RequestBody UpdateStatusRequest request) {
        userService.updateUserStatus(id, request.getEnabled());
        return ApiResponse.ok("更新成功", null);
    }

    @Data
    public static class UpdateStatusRequest {
        private Boolean enabled;
    }
}
