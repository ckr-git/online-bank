package com.onlinebank.workflow.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.onlinebank.common.exception.BizException;
import com.onlinebank.common.result.Result;
import com.onlinebank.common.result.ResultCode;
import com.onlinebank.workflow.dto.TaskVO;
import com.onlinebank.workflow.dto.WorkflowInstanceVO;
import com.onlinebank.workflow.entity.WorkflowDefinition;
import com.onlinebank.workflow.entity.WorkflowInstance;
import com.onlinebank.workflow.service.WorkflowQueryService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin/workflow")
@RequiredArgsConstructor
public class WorkflowAdminController {

    private final WorkflowQueryService workflowQueryService;

    @GetMapping("/pending")
    public Result<Page<TaskVO>> getPendingTasks(
            @RequestHeader("X-User-Type") String userType,
            @RequestHeader(value = "X-User-Roles", required = false) String roles,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        ensureAdmin(userType);
        return Result.success(workflowQueryService.getPendingTasks(resolveWorkflowRole(roles), null, page, size));
    }

    @GetMapping("/processed")
    public Result<Page<TaskVO>> getProcessedTasks(
            @RequestHeader("X-User-Type") String userType,
            @RequestHeader("X-User-Id") Long userId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        ensureAdmin(userType);
        return Result.success(workflowQueryService.getProcessedTasks(userId, page, size));
    }

    @GetMapping("/instance/{id}")
    public Result<WorkflowInstanceVO> getInstanceDetail(
            @RequestHeader("X-User-Type") String userType,
            @PathVariable Long id) {
        ensureAdmin(userType);
        return Result.success(workflowQueryService.getInstanceDetail(id));
    }

    @GetMapping("/instance/biz")
    public Result<WorkflowInstance> getInstanceByBiz(
            @RequestHeader("X-User-Type") String userType,
            @RequestParam String bizType,
            @RequestParam String bizId) {
        ensureAdmin(userType);
        return Result.success(workflowQueryService.getInstanceByBiz(bizType, bizId));
    }

    @GetMapping("/definitions")
    public Result<List<WorkflowDefinition>> listDefinitions(
            @RequestHeader("X-User-Type") String userType) {
        ensureAdmin(userType);
        return Result.success(workflowQueryService.listDefinitions());
    }

    private void ensureAdmin(String userType) {
        if (!"ADMIN".equalsIgnoreCase(userType)) {
            throw new BizException(ResultCode.FORBIDDEN);
        }
    }

    private String resolveWorkflowRole(String roles) {
        if (roles == null || roles.isBlank()) {
            return null;
        }
        for (String role : roles.split(",")) {
            String trimmed = role.trim();
            if ("ROLE_RISK_OFFICER".equals(trimmed) || "ROLE_MANAGER".equals(trimmed) || "ROLE_ADMIN".equals(trimmed)) {
                return trimmed;
            }
        }
        return null;
    }
}
