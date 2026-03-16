package com.onlinebank.risk.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.onlinebank.common.exception.BizException;
import com.onlinebank.common.result.Result;
import com.onlinebank.common.result.ResultCode;
import com.onlinebank.risk.dto.BlacklistRequest;
import com.onlinebank.risk.dto.RiskDecisionDetailResponse;
import com.onlinebank.risk.dto.RiskRuleRequest;
import com.onlinebank.risk.entity.RiskBlacklist;
import com.onlinebank.risk.entity.RiskDecision;
import com.onlinebank.risk.entity.RiskRule;
import com.onlinebank.risk.service.RiskAdminService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/v1/admin/risk")
@RequiredArgsConstructor
public class RiskAdminController {

    private final RiskAdminService riskAdminService;

    @GetMapping("/rules")
    public Result<Page<RiskRule>> listRules(
            @RequestHeader("X-User-Type") String userType,
            @RequestParam(required = false) String bizType,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        ensureAdmin(userType);
        return Result.success(riskAdminService.listRules(bizType, page, size));
    }

    @PostMapping("/rules")
    public Result<RiskRule> createRule(
            @RequestHeader("X-User-Type") String userType,
            @RequestBody @Valid RiskRuleRequest request) {
        ensureAdmin(userType);
        return Result.success(riskAdminService.createRule(request));
    }

    @PutMapping("/rules/{id}")
    public Result<RiskRule> updateRule(
            @RequestHeader("X-User-Type") String userType,
            @PathVariable Long id,
            @RequestBody @Valid RiskRuleRequest request) {
        ensureAdmin(userType);
        return Result.success(riskAdminService.updateRule(id, request));
    }

    @PutMapping("/rules/{id}/status")
    public Result<Void> updateRuleStatus(
            @RequestHeader("X-User-Type") String userType,
            @PathVariable Long id,
            @RequestParam Integer status) {
        ensureAdmin(userType);
        riskAdminService.updateRuleStatus(id, status);
        return Result.success();
    }

    @GetMapping("/blacklist")
    public Result<Page<RiskBlacklist>> listBlacklist(
            @RequestHeader("X-User-Type") String userType,
            @RequestParam(required = false) String type,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        ensureAdmin(userType);
        return Result.success(riskAdminService.listBlacklist(type, page, size));
    }

    @PostMapping("/blacklist")
    public Result<RiskBlacklist> addBlacklist(
            @RequestHeader("X-User-Type") String userType,
            @RequestBody @Valid BlacklistRequest request) {
        ensureAdmin(userType);
        return Result.success(riskAdminService.addBlacklist(request));
    }

    @DeleteMapping("/blacklist/{id}")
    public Result<Void> removeBlacklist(
            @RequestHeader("X-User-Type") String userType,
            @PathVariable Long id) {
        ensureAdmin(userType);
        riskAdminService.removeBlacklist(id);
        return Result.success();
    }

    @GetMapping("/decisions")
    public Result<Page<RiskDecision>> listDecisions(
            @RequestHeader("X-User-Type") String userType,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) String bizType,
            @RequestParam(required = false) String decision,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        ensureAdmin(userType);
        return Result.success(riskAdminService.listDecisions(userId, bizType, decision, startDate, endDate, page, size));
    }

    @GetMapping("/decisions/{id}")
    public Result<RiskDecisionDetailResponse> getDecisionDetail(
            @RequestHeader("X-User-Type") String userType,
            @PathVariable Long id) {
        ensureAdmin(userType);
        return Result.success(riskAdminService.getDecisionDetail(id));
    }

    private void ensureAdmin(String userType) {
        if (!"ADMIN".equalsIgnoreCase(userType)) {
            throw new BizException(ResultCode.FORBIDDEN);
        }
    }
}
