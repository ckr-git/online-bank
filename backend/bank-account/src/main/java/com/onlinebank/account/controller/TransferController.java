package com.onlinebank.account.controller;

import com.onlinebank.account.dto.PayeeRequest;
import com.onlinebank.account.dto.TransferRequest;
import com.onlinebank.account.entity.Payee;
import com.onlinebank.account.service.TransferService;
import com.onlinebank.common.audit.Audited;
import com.onlinebank.common.result.Result;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class TransferController {

    private final TransferService transferService;

    @Audited(action = "TRANSFER_EXECUTE", resourceType = "TRANSFER")
    @PostMapping("/transfer")
    public Result<String> transfer(
            @RequestHeader("X-User-Id") Long userId,
            @Valid @RequestBody TransferRequest request) {
        return Result.success(transferService.transfer(userId, request));
    }

    @GetMapping("/payees")
    public Result<List<Payee>> listPayees(@RequestHeader("X-User-Id") Long userId) {
        return Result.success(transferService.listPayees(userId));
    }

    @PostMapping("/payees")
    public Result<Long> addPayee(
            @RequestHeader("X-User-Id") Long userId,
            @Valid @RequestBody PayeeRequest request) {
        return Result.success(transferService.addPayee(userId, request));
    }

    @DeleteMapping("/payees/{id}")
    public Result<Void> deletePayee(
            @RequestHeader("X-User-Id") Long userId,
            @PathVariable Long id) {
        transferService.deletePayee(userId, id);
        return Result.success();
    }
}
