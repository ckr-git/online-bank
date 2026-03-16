package com.onlinebank.account.controller;

import com.onlinebank.account.dto.FinanceBuyRequest;
import com.onlinebank.account.dto.FinanceHoldingVO;
import com.onlinebank.account.dto.FinanceProductVO;
import com.onlinebank.account.service.FinanceService;
import com.onlinebank.common.audit.Audited;
import com.onlinebank.common.result.Result;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/finance")
@RequiredArgsConstructor
public class FinanceController {

    private final FinanceService financeService;

    @GetMapping("/products")
    public Result<List<FinanceProductVO>> listProducts() {
        return Result.success(financeService.listProducts());
    }

    @GetMapping("/products/{id}")
    public Result<FinanceProductVO> getProduct(@PathVariable Long id) {
        return Result.success(financeService.getProduct(id));
    }

    @Audited(action = "FINANCE_BUY", resourceType = "FINANCE_HOLDING")
    @PostMapping("/buy")
    public Result<Long> buy(
            @RequestHeader("X-User-Id") Long userId,
            @Valid @RequestBody FinanceBuyRequest request) {
        return Result.success(financeService.buy(userId, request));
    }

    @GetMapping("/holdings")
    public Result<List<FinanceHoldingVO>> listHoldings(
            @RequestHeader("X-User-Id") Long userId) {
        return Result.success(financeService.listHoldings(userId));
    }

    @Audited(action = "FINANCE_REDEEM", resourceType = "FINANCE_HOLDING")
    @PostMapping("/holdings/{id}/redeem")
    public Result<Void> redeem(
            @RequestHeader("X-User-Id") Long userId,
            @PathVariable Long id) {
        financeService.redeem(userId, id);
        return Result.success();
    }
}
