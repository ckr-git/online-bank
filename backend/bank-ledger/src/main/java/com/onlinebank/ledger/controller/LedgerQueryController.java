package com.onlinebank.ledger.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.onlinebank.common.exception.BizException;
import com.onlinebank.common.result.Result;
import com.onlinebank.common.result.ResultCode;
import com.onlinebank.ledger.dto.*;
import com.onlinebank.ledger.entity.AccountingPolicy;
import com.onlinebank.ledger.entity.GlAccount;
import com.onlinebank.ledger.entity.GlJournal;
import com.onlinebank.ledger.service.AccountingPolicyService;
import com.onlinebank.ledger.service.LedgerQueryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/admin/ledger")
@RequiredArgsConstructor
public class LedgerQueryController {

    private final LedgerQueryService ledgerQueryService;
    private final AccountingPolicyService accountingPolicyService;

    @GetMapping("/journals")
    public Result<Page<GlJournal>> listJournals(
            @RequestHeader("X-User-Type") String userType,
            @RequestParam(required = false) String bizType,
            @RequestParam(required = false) String bizId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        ensureAdmin(userType);
        return Result.success(ledgerQueryService.listJournals(bizType, bizId, startDate, endDate, page, size));
    }

    @GetMapping("/journals/{id}")
    public Result<JournalVO> getJournal(
            @RequestHeader("X-User-Type") String userType,
            @PathVariable Long id) {
        ensureAdmin(userType);
        return Result.success(ledgerQueryService.getJournal(id));
    }

    @GetMapping("/accounts")
    public Result<List<GlAccount>> listAccounts(
            @RequestHeader("X-User-Type") String userType) {
        ensureAdmin(userType);
        return Result.success(ledgerQueryService.listAccounts());
    }

    @GetMapping("/trial-balance")
    public Result<TrialBalanceVO> getTrialBalance(
            @RequestHeader("X-User-Type") String userType) {
        ensureAdmin(userType);
        return Result.success(ledgerQueryService.getTrialBalance());
    }

    @GetMapping("/policies")
    public Result<Page<AccountingPolicy>> listPolicies(
            @RequestHeader("X-User-Type") String userType,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        ensureAdmin(userType);
        return Result.success(accountingPolicyService.listPolicies(page, size));
    }

    @PostMapping("/policies")
    public Result<AccountingPolicy> createPolicy(
            @RequestHeader("X-User-Type") String userType,
            @RequestBody @Valid AccountingPolicyRequest request) {
        ensureAdmin(userType);
        return Result.success(accountingPolicyService.createPolicy(request));
    }

    @PutMapping("/policies/{id}")
    public Result<AccountingPolicy> updatePolicy(
            @RequestHeader("X-User-Type") String userType,
            @PathVariable Long id,
            @RequestBody @Valid AccountingPolicyRequest request) {
        ensureAdmin(userType);
        return Result.success(accountingPolicyService.updatePolicy(id, request));
    }

    private void ensureAdmin(String userType) {
        if (!"ADMIN".equalsIgnoreCase(userType)) {
            throw new BizException(ResultCode.FORBIDDEN);
        }
    }
}
