package com.lab.booking.service;

import com.lab.booking.dto.auth.LoginRequest;
import com.lab.booking.dto.auth.LoginResponse;
import com.lab.booking.dto.auth.RefreshTokenRequest;
import com.lab.booking.dto.auth.RegisterRequest;

public interface AuthService {
    void register(RegisterRequest request);
    LoginResponse login(LoginRequest request);
    LoginResponse refresh(RefreshTokenRequest request);
    void logout(RefreshTokenRequest request);
}
