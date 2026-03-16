package com.onlinebank.ledger.controller;

import com.onlinebank.common.audit.Audited;
import com.onlinebank.common.exception.BizException;
import com.onlinebank.common.result.Result;
import com.onlinebank.common.result.ResultCode;
import com.onlinebank.ledger.dto.BalanceVO;
import com.onlinebank.ledger.dto.JournalVO;
import com.onlinebank.ledger.dto.PostLedgerRequest;
import com.onlinebank.ledger.service.BalanceProjectionService;
import com.onlinebank.ledger.service.LedgerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/ledger")
@RequiredArgsConstructor
public class LedgerController {

    private final LedgerService ledgerService;
    private final BalanceProjectionService balanceProjectionService;

    @Audited(action = "LEDGER_POST", resourceType = "JOURNAL")
    @PostMapping("/post")
    public Result<JournalVO> post(
            @RequestHeader(value = "X-User-Id", required = false) Long userId,
            @RequestBody @Valid PostLedgerRequest request) {
        return Result.success(ledgerService.post(request, userId));
    }

    @Audited(action = "LEDGER_REVERSE", resourceType = "JOURNAL")
    @PostMapping("/reverse/{journalId}")
    public Result<JournalVO> reverse(
            @RequestHeader("X-User-Id") Long userId,
            @RequestHeader("X-User-Type") String userType,
            @PathVariable Long journalId,
            @RequestParam(defaultValue = "") String reason) {
        if (!"ADMIN".equalsIgnoreCase(userType)) {
            throw new BizException(ResultCode.FORBIDDEN);
        }
        return Result.success(ledgerService.reverseJournal(journalId, reason, userId));
    }

    @GetMapping("/balance/{accountId}")
    public Result<List<BalanceVO>> getBalance(@PathVariable Long accountId) {
        return Result.success(balanceProjectionService.getAccountBalances(accountId));
    }
}
