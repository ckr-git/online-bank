package com.onlinebank.auth.service;

import com.onlinebank.auth.dto.LoginRequest;
import com.onlinebank.auth.dto.LoginResponse;
import com.onlinebank.auth.dto.RegisterRequest;

public interface AuthService {
    Long register(RegisterRequest request);
    LoginResponse login(LoginRequest request);
    void sendSmsCode(String phone);
    LoginResponse refreshToken(String token);
}
