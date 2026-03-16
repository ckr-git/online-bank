package com.onlinebank.account.controller;

import com.onlinebank.account.dto.*;
import com.onlinebank.common.audit.Audited;
import com.onlinebank.account.service.CreditCardService;
import com.onlinebank.common.result.Result;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/credit-card")
@RequiredArgsConstructor
public class CreditCardController {

    private final CreditCardService creditCardService;

    @Audited(action = "CREDIT_CARD_APPLY", resourceType = "CREDIT_CARD")
    @PostMapping("/apply")
    public Result<Long> apply(
            @RequestHeader("X-User-Id") Long userId,
            @Valid @RequestBody CreditCardApplyRequest request) {
        return Result.success(creditCardService.apply(userId, request));
    }

    @GetMapping("/list")
    public Result<List<CreditCardVO>> list(@RequestHeader("X-User-Id") Long userId) {
        return Result.success(creditCardService.listByUser(userId));
    }

    @GetMapping("/{id}")
    public Result<CreditCardVO> detail(
            @RequestHeader("X-User-Id") Long userId,
            @PathVariable Long id) {
        return Result.success(creditCardService.getById(userId, id));
    }

    @GetMapping("/{id}/bills")
    public Result<List<CreditBillVO>> bills(
            @RequestHeader("X-User-Id") Long userId,
            @PathVariable Long id) {
        return Result.success(creditCardService.getBills(userId, id));
    }

    @Audited(action = "CREDIT_CARD_REPAY", resourceType = "CREDIT_BILL")
    @PostMapping("/repay")
    public Result<Void> repay(
            @RequestHeader("X-User-Id") Long userId,
            @Valid @RequestBody CreditRepayRequest request) {
        creditCardService.repay(userId, request);
        return Result.success();
    }
}
