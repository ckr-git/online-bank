package com.onlinebank.account.controller;

import com.onlinebank.account.dto.DepositRequest;
import com.onlinebank.account.dto.DepositVO;
import com.onlinebank.account.service.DepositService;
import com.onlinebank.common.audit.Audited;
import com.onlinebank.common.result.Result;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/deposit")
@RequiredArgsConstructor
public class DepositController {

    private final DepositService depositService;

    @Audited(action = "DEPOSIT_CREATE", resourceType = "DEPOSIT")
    @PostMapping
    public Result<Long> create(
            @RequestHeader("X-User-Id") Long userId,
            @Valid @RequestBody DepositRequest request) {
        return Result.success(depositService.create(userId, request));
    }

    @GetMapping("/list")
    public Result<List<DepositVO>> list(@RequestHeader("X-User-Id") Long userId) {
        return Result.success(depositService.listByUser(userId));
    }

    @GetMapping("/{id}")
    public Result<DepositVO> detail(
            @RequestHeader("X-User-Id") Long userId,
            @PathVariable Long id) {
        return Result.success(depositService.getById(userId, id));
    }

    @Audited(action = "DEPOSIT_WITHDRAW", resourceType = "DEPOSIT")
    @PostMapping("/{id}/withdraw")
    public Result<Void> withdraw(
            @RequestHeader("X-User-Id") Long userId,
            @PathVariable Long id) {
        depositService.withdraw(userId, id);
        return Result.success();
    }
}
