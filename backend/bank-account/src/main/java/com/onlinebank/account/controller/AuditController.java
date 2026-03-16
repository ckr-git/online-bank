package com.onlinebank.account.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.onlinebank.common.audit.AuditEvent;
import com.onlinebank.common.audit.AuditEventMapper;
import com.onlinebank.common.exception.BizException;
import com.onlinebank.common.result.Result;
import com.onlinebank.common.result.ResultCode;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/v1/admin/audit")
@RequiredArgsConstructor
public class AuditController {

    private final AuditEventMapper auditEventMapper;

    @GetMapping("/logs")
    public Result<Page<AuditEvent>> queryLogs(
            @RequestHeader("X-User-Type") String userType,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) String auditUserType,
            @RequestParam(required = false) String action,
            @RequestParam(required = false) String resourceType,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {

        if (!"ADMIN".equalsIgnoreCase(userType)) {
            throw new BizException(ResultCode.FORBIDDEN);
        }

        LambdaQueryWrapper<AuditEvent> wrapper = new LambdaQueryWrapper<AuditEvent>()
                .eq(userId != null, AuditEvent::getUserId, userId)
                .eq(auditUserType != null, AuditEvent::getUserType, auditUserType)
                .eq(action != null, AuditEvent::getAction, action)
                .eq(resourceType != null, AuditEvent::getResourceType, resourceType)
                .ge(startDate != null, AuditEvent::getCreatedAt, startDate)
                .le(endDate != null, AuditEvent::getCreatedAt, endDate)
                .orderByDesc(AuditEvent::getCreatedAt);

        return Result.success(auditEventMapper.selectPage(new Page<>(page, size), wrapper));
    }
}
