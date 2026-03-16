package com.onlinebank.auth.service.impl;

import cn.hutool.crypto.SecureUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.onlinebank.auth.dto.AdminLoginRequest;
import com.onlinebank.auth.dto.AdminLoginResponse;
import com.onlinebank.auth.entity.AdminUser;
import com.onlinebank.auth.mapper.AdminRolePermissionMapper;
import com.onlinebank.auth.mapper.AdminUserMapper;
import com.onlinebank.auth.mapper.AdminUserRoleMapper;
import com.onlinebank.auth.service.AdminAuthService;
import com.onlinebank.auth.util.JwtUtil;
import com.onlinebank.common.constant.AuthConstant;
import com.onlinebank.common.exception.BizException;
import com.onlinebank.common.result.ResultCode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class AdminAuthServiceImpl implements AdminAuthService {

    private final AdminUserMapper adminUserMapper;
    private final AdminUserRoleMapper adminUserRoleMapper;
    private final AdminRolePermissionMapper adminRolePermissionMapper;
    private final JwtUtil jwtUtil;

    @Override
    public AdminLoginResponse login(AdminLoginRequest request) {
        AdminUser admin = adminUserMapper.selectOne(
                new LambdaQueryWrapper<AdminUser>()
                        .eq(AdminUser::getUsername, request.getUsername()));
        if (admin == null) {
            throw new BizException(ResultCode.ADMIN_NOT_FOUND);
        }

        if (admin.getStatus() != null && admin.getStatus() == 2) {
            throw new BizException(ResultCode.ADMIN_ACCOUNT_LOCKED);
        }

        if (admin.getLockTime() != null && admin.getLockTime().isAfter(LocalDateTime.now())) {
            throw new BizException(ResultCode.ADMIN_ACCOUNT_LOCKED);
        }

        String hashed = SecureUtil.sha256(request.getPassword() + admin.getSalt());
        if (!hashed.equals(admin.getPassword())) {
            handleLoginFail(admin);
            throw new BizException(ResultCode.PASSWORD_ERROR);
        }

        admin.setLoginFailCount(0);
        admin.setLockTime(null);
        admin.setLastLoginAt(LocalDateTime.now());
        adminUserMapper.updateById(admin);

        List<String> roles = getRoles(admin.getId());
        if (roles.isEmpty()) {
            throw new BizException(ResultCode.FORBIDDEN);
        }
        List<String> permissions = getPermissions(admin.getId());

        String token = jwtUtil.generateAdminToken(admin.getId(), roles);

        AdminLoginResponse response = new AdminLoginResponse();
        response.setToken(token);
        response.setExpireIn((long) AuthConstant.TOKEN_EXPIRE_MINUTES * 60);
        response.setUsername(admin.getUsername());
        response.setRealName(admin.getRealName());
        response.setRoles(roles);
        response.setPermissions(permissions);
        return response;
    }

    @Override
    public AdminLoginResponse getAdminInfo(Long userId) {
        AdminUser admin = adminUserMapper.selectById(userId);
        if (admin == null) {
            throw new BizException(ResultCode.ADMIN_NOT_FOUND);
        }

        AdminLoginResponse response = new AdminLoginResponse();
        response.setUsername(admin.getUsername());
        response.setRealName(admin.getRealName());
        response.setRoles(getRoles(userId));
        response.setPermissions(getPermissions(userId));
        return response;
    }

    @Override
    public List<String> getRoles(Long userId) {
        return adminUserRoleMapper.findRoleCodesByUserId(userId);
    }

    @Override
    public List<String> getPermissions(Long userId) {
        return adminRolePermissionMapper.findPermCodesByUserId(userId);
    }

    private void handleLoginFail(AdminUser admin) {
        int failCount = (admin.getLoginFailCount() == null ? 0 : admin.getLoginFailCount()) + 1;
        admin.setLoginFailCount(failCount);
        if (failCount >= AuthConstant.MAX_LOGIN_FAIL_COUNT) {
            admin.setLockTime(LocalDateTime.now().plusMinutes(AuthConstant.LOCK_MINUTES));
            log.warn("Admin account locked: {}", admin.getUsername());
        }
        adminUserMapper.updateById(admin);
    }
}
