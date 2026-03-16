package com.onlinebank.auth.controller;

import com.onlinebank.auth.dto.AdminLoginRequest;
import com.onlinebank.auth.dto.AdminLoginResponse;
import com.onlinebank.auth.service.AdminAuthService;
import com.onlinebank.auth.util.JwtUtil;
import com.onlinebank.common.audit.Audited;
import com.onlinebank.common.exception.BizException;
import com.onlinebank.common.result.Result;
import com.onlinebank.common.result.ResultCode;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/admin/auth")
@RequiredArgsConstructor
public class AdminAuthController {

    private final AdminAuthService adminAuthService;
    private final JwtUtil jwtUtil;

    @Audited(action = "ADMIN_LOGIN", resourceType = "AUTH")
    @PostMapping("/login")
    public Result<AdminLoginResponse> login(@RequestBody @Valid AdminLoginRequest request) {
        return Result.success(adminAuthService.login(request));
    }

    @GetMapping("/info")
    public Result<AdminLoginResponse> getAdminInfo(@RequestHeader("Authorization") String authorization) {
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            throw new BizException(ResultCode.TOKEN_INVALID);
        }
        String token = authorization.substring(7);
        if (!jwtUtil.validateToken(token)) {
            throw new BizException(ResultCode.TOKEN_INVALID);
        }
        if (!"ADMIN".equalsIgnoreCase(jwtUtil.getUserType(token))) {
            throw new BizException(ResultCode.FORBIDDEN);
        }
        Long userId = jwtUtil.getUserId(token);
        return Result.success(adminAuthService.getAdminInfo(userId));
    }
}
