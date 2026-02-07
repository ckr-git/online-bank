package com.onlinebank.account.controller;

import com.onlinebank.account.dto.AccountVO;
import com.onlinebank.account.dto.TransactionVO;
import com.onlinebank.account.service.AccountService;
import com.onlinebank.common.result.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/account")
@RequiredArgsConstructor
public class AccountController {

    private final AccountService accountService;

    @GetMapping("/list")
    public Result<List<AccountVO>> list(@RequestHeader("X-User-Id") Long userId) {
        return Result.success(accountService.listByUserId(userId));
    }

    @GetMapping("/{id}")
    public Result<AccountVO> detail(@RequestHeader("X-User-Id") Long userId, @PathVariable Long id) {
        return Result.success(accountService.getById(userId, id));
    }

    @GetMapping("/{id}/transactions")
    public Result<List<TransactionVO>> transactions(
            @RequestHeader("X-User-Id") Long userId,
            @PathVariable Long id,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        if (page < 1) page = 1;
        if (size < 1) size = 10;
        if (size > 100) size = 100;
        return Result.success(accountService.listTransactions(userId, id, page, size));
    }
}
