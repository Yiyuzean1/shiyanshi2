package com.lab.booking.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.lab.booking.common.BizException;
import com.lab.booking.common.ErrorCode;
import com.lab.booking.dto.user.ChangePasswordRequest;
import com.lab.booking.dto.user.UpdateProfileRequest;
import com.lab.booking.dto.user.UserProfileDto;
import com.lab.booking.entity.User;
import com.lab.booking.entity.UserProfile;
import com.lab.booking.mapper.UserMapper;
import com.lab.booking.mapper.UserProfileMapper;
import com.lab.booking.security.SecurityUtils;
import com.lab.booking.service.UserService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;
    private final UserProfileMapper userProfileMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    public UserProfileDto getCurrentProfile() {
        Long userId = SecurityUtils.currentUserId();
        User user = userMapper.selectById(userId);
        UserProfile profile = userProfileMapper.selectById(userId);
        UserProfileDto dto = new UserProfileDto();
        dto.setUserId(user.getId());
        dto.setAccountNo(user.getAccountNo());
        dto.setUsername(user.getUsername());
        dto.setRole(user.getRole());
        if (profile != null) {
            dto.setSubject(profile.getSubject());
            dto.setPhone(profile.getPhone());
            dto.setAddress(profile.getAddress());
            dto.setGender(profile.getGender());
            dto.setBirthday(profile.getBirthday());
            dto.setAvatarUrl(profile.getAvatarUrl());
        }
        return dto;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateCurrentProfile(UpdateProfileRequest request) {
        Long userId = SecurityUtils.currentUserId();
        UserProfile profile = userProfileMapper.selectById(userId);
        if (profile == null) {
            profile = new UserProfile();
            profile.setUserId(userId);
            userProfileMapper.insert(profile);
        }
        profile.setSubject(request.getSubject());
        profile.setPhone(request.getPhone());
        profile.setAddress(request.getAddress());
        profile.setGender(request.getGender());
        profile.setBirthday(request.getBirthday());
        profile.setAvatarUrl(request.getAvatarUrl());
        userProfileMapper.updateById(profile);
    }

    @Override
    public void changePassword(ChangePasswordRequest request) {
        Long userId = SecurityUtils.currentUserId();
        User user = userMapper.selectById(userId);
        boolean pass = passwordEncoder.matches(request.getOldPassword(), user.getPassword())
            || request.getOldPassword().equals(user.getPassword());
        if (!pass) {
            throw new BizException(ErrorCode.PASSWORD_ERROR);
        }
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userMapper.updateById(user);
    }

    @Override
    public List<User> listUsers(String role) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        if (role != null && !role.isBlank()) {
            wrapper.eq(User::getRole, role);
        }
        return userMapper.selectList(wrapper.orderByDesc(User::getCreatedAt));
    }

    @Override
    public void updateUserStatus(Long userId, Boolean enabled) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BizException(ErrorCode.USER_NOT_FOUND);
        }
        user.setEnabled(enabled);
        userMapper.updateById(user);
    }
}
