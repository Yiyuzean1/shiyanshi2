package com.lab.booking.service;

import com.lab.booking.dto.user.ChangePasswordRequest;
import com.lab.booking.dto.user.UpdateProfileRequest;
import com.lab.booking.dto.user.UserProfileDto;
import com.lab.booking.entity.User;
import java.util.List;

public interface UserService {
    UserProfileDto getCurrentProfile();
    void updateCurrentProfile(UpdateProfileRequest request);
    void changePassword(ChangePasswordRequest request);
    List<User> listUsers(String role);
    void updateUserStatus(Long userId, Boolean enabled);
}
