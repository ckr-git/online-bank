package com.onlinebank.auth.controller;

import com.onlinebank.auth.dto.LoginRequest;
import com.onlinebank.auth.dto.LoginResponse;
import com.onlinebank.auth.dto.RegisterRequest;
import com.onlinebank.auth.service.AuthService;
import com.onlinebank.common.audit.Audited;
import com.onlinebank.common.result.Result;
import com.onlinebank.common.exception.BizException;
import com.onlinebank.common.result.ResultCode;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @Audited(action = "USER_REGISTER", resourceType = "USER")
    @PostMapping("/register")
    public Result<Long> register(@Valid @RequestBody RegisterRequest request) {
        return Result.success(authService.register(request));
    }

    @Audited(action = "USER_LOGIN", resourceType = "AUTH")
    @PostMapping("/login")
    public Result<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return Result.success(authService.login(request));
    }

    @PostMapping("/sms/send")
    public Result<Void> sendSmsCode(@RequestParam String phone) {
        if (phone == null || !phone.matches("^1[3-9]\\d{9}$")) {
            throw new BizException(ResultCode.PARAM_ERROR);
        }
        authService.sendSmsCode(phone);
        return Result.success();
    }

    @PostMapping("/refresh")
    public Result<LoginResponse> refresh(@RequestHeader("Authorization") String token) {
        String realToken = token.replace("Bearer ", "");
        return Result.success(authService.refreshToken(realToken));
    }
}
