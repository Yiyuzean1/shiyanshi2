package com.lab.booking.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.lab.booking.common.BizException;
import com.lab.booking.common.ErrorCode;
import com.lab.booking.dto.auth.LoginRequest;
import com.lab.booking.dto.auth.LoginResponse;
import com.lab.booking.dto.auth.RefreshTokenRequest;
import com.lab.booking.dto.auth.RegisterRequest;
import com.lab.booking.entity.RefreshToken;
import com.lab.booking.entity.User;
import com.lab.booking.entity.UserProfile;
import com.lab.booking.enums.UserRole;
import com.lab.booking.mapper.RefreshTokenMapper;
import com.lab.booking.mapper.UserMapper;
import com.lab.booking.mapper.UserProfileMapper;
import com.lab.booking.security.JwtTokenProvider;
import com.lab.booking.security.LoginUser;
import com.lab.booking.service.AuthService;
import io.jsonwebtoken.Claims;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserMapper userMapper;
    private final UserProfileMapper userProfileMapper;
    private final RefreshTokenMapper refreshTokenMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void register(RegisterRequest request) {
        User exists = userMapper.selectOne(new LambdaQueryWrapper<User>()
            .eq(User::getAccountNo, request.getAccountNo()));
        if (exists != null) {
            throw new BizException(ErrorCode.USERNAME_EXISTS, "学号/工号已存在");
        }
        UserRole.valueOf(request.getRole());
        if ("TEACHER".equals(request.getRole()) && (request.getSubject() == null || request.getSubject().isBlank())) {
            throw new BizException(ErrorCode.PARAM_INVALID, "教师注册必须填写所属学科");
        }
        User user = new User();
        user.setAccountNo(request.getAccountNo());
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(request.getRole());
        user.setEnabled(true);
        userMapper.insert(user);

        UserProfile profile = new UserProfile();
        profile.setUserId(user.getId());
        profile.setSubject(request.getSubject());
        userProfileMapper.insert(profile);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public LoginResponse login(LoginRequest request) {
        User user = userMapper.selectOne(new LambdaQueryWrapper<User>().eq(User::getAccountNo, request.getAccountNo()));
        if (user == null || !Boolean.TRUE.equals(user.getEnabled())) {
            throw new BizException(ErrorCode.PASSWORD_ERROR);
        }
        boolean pass = passwordEncoder.matches(request.getPassword(), user.getPassword())
            || request.getPassword().equals(user.getPassword());
        if (!pass) {
            throw new BizException(ErrorCode.PASSWORD_ERROR);
        }
        LoginUser loginUser = new LoginUser(user.getId(), user.getUsername(), user.getPassword(), user.getRole(), true);
        String accessToken = jwtTokenProvider.createAccessToken(loginUser);
        String refreshToken = jwtTokenProvider.createRefreshToken(loginUser);
        saveRefreshToken(loginUser.getId(), refreshToken);
        return LoginResponse.builder()
            .accessToken(accessToken)
            .refreshToken(refreshToken)
            .userId(loginUser.getId())
            .accountNo(user.getAccountNo())
            .username(loginUser.getUsername())
            .role(loginUser.getRole())
            .build();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public LoginResponse refresh(RefreshTokenRequest request) {
        if (!jwtTokenProvider.isValid(request.getRefreshToken())) {
            throw new BizException(ErrorCode.UNAUTHORIZED);
        }
        Claims claims = jwtTokenProvider.parseClaims(request.getRefreshToken());
        String type = claims.get("type", String.class);
        if (!"refresh".equals(type)) {
            throw new BizException(ErrorCode.UNAUTHORIZED);
        }
        RefreshToken refreshToken = refreshTokenMapper.selectOne(new LambdaQueryWrapper<RefreshToken>()
            .eq(RefreshToken::getToken, request.getRefreshToken())
            .eq(RefreshToken::getRevoked, false));
        if (refreshToken == null || refreshToken.getExpireAt().isBefore(LocalDateTime.now())) {
            throw new BizException(ErrorCode.UNAUTHORIZED);
        }
        User user = userMapper.selectById(refreshToken.getUserId());
        if (user == null || !Boolean.TRUE.equals(user.getEnabled())) {
            throw new BizException(ErrorCode.UNAUTHORIZED);
        }
        LoginUser loginUser = new LoginUser(user.getId(), user.getUsername(), user.getPassword(), user.getRole(), true);
        String accessToken = jwtTokenProvider.createAccessToken(loginUser);
        String newRefreshToken = jwtTokenProvider.createRefreshToken(loginUser);

        refreshToken.setRevoked(true);
        refreshTokenMapper.updateById(refreshToken);
        saveRefreshToken(user.getId(), newRefreshToken);

        return LoginResponse.builder()
            .accessToken(accessToken)
            .refreshToken(newRefreshToken)
            .userId(user.getId())
            .accountNo(user.getAccountNo())
            .username(user.getUsername())
            .role(user.getRole())
            .build();
    }

    @Override
    public void logout(RefreshTokenRequest request) {
        RefreshToken refreshToken = refreshTokenMapper.selectOne(new LambdaQueryWrapper<RefreshToken>()
            .eq(RefreshToken::getToken, request.getRefreshToken())
            .eq(RefreshToken::getRevoked, false));
        if (refreshToken != null) {
            refreshToken.setRevoked(true);
            refreshTokenMapper.updateById(refreshToken);
        }
    }

    private void saveRefreshToken(Long userId, String refreshToken) {
        RefreshToken token = new RefreshToken();
        token.setUserId(userId);
        token.setToken(refreshToken);
        token.setRevoked(false);
        token.setExpireAt(LocalDateTime.now().plusSeconds(jwtTokenProvider.getRefreshExpireMs() / 1000));
        refreshTokenMapper.insert(token);
    }
}
