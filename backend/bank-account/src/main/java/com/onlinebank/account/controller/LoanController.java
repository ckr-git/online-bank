package com.onlinebank.account.controller;

import com.onlinebank.account.dto.LoanApplyRequest;
import com.onlinebank.account.dto.LoanVO;
import com.onlinebank.account.dto.RepaymentPlanVO;
import com.onlinebank.account.service.LoanService;
import com.onlinebank.common.audit.Audited;
import com.onlinebank.common.result.Result;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/loan")
@RequiredArgsConstructor
public class LoanController {

    private final LoanService loanService;

    @Audited(action = "LOAN_APPLY", resourceType = "LOAN")
    @PostMapping("/apply")
    public Result<Long> apply(
            @RequestHeader("X-User-Id") Long userId,
            @Valid @RequestBody LoanApplyRequest request) {
        return Result.success(loanService.apply(userId, request));
    }

    @GetMapping("/list")
    public Result<List<LoanVO>> list(@RequestHeader("X-User-Id") Long userId) {
        return Result.success(loanService.listByUser(userId));
    }

    @GetMapping("/{id}")
    public Result<LoanVO> detail(
            @RequestHeader("X-User-Id") Long userId,
            @PathVariable Long id) {
        return Result.success(loanService.getById(userId, id));
    }

    @GetMapping("/{id}/plan")
    public Result<List<RepaymentPlanVO>> repaymentPlan(
            @RequestHeader("X-User-Id") Long userId,
            @PathVariable Long id) {
        return Result.success(loanService.getRepaymentPlan(userId, id));
    }

    @Audited(action = "LOAN_REPAY", resourceType = "LOAN")
    @PostMapping("/{id}/repay/{planId}")
    public Result<Void> repay(
            @RequestHeader("X-User-Id") Long userId,
            @PathVariable Long id,
            @PathVariable Long planId) {
        loanService.repay(userId, id, planId);
        return Result.success();
    }
}
