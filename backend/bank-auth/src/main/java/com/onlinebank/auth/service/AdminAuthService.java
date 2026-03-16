package com.onlinebank.auth.service;

import com.onlinebank.auth.dto.AdminLoginRequest;
import com.onlinebank.auth.dto.AdminLoginResponse;

import java.util.List;

public interface AdminAuthService {
    AdminLoginResponse login(AdminLoginRequest request);
    AdminLoginResponse getAdminInfo(Long userId);
    List<String> getRoles(Long userId);
    List<String> getPermissions(Long userId);
}
