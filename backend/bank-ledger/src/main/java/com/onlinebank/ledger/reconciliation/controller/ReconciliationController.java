package com.onlinebank.ledger.reconciliation.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.onlinebank.common.exception.BizException;
import com.onlinebank.common.result.Result;
import com.onlinebank.common.result.ResultCode;
import com.onlinebank.ledger.reconciliation.entity.ReconciliationDetail;
import com.onlinebank.ledger.reconciliation.entity.ReconciliationTask;
import com.onlinebank.ledger.reconciliation.service.ReconciliationService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/admin/ledger/reconciliation")
@RequiredArgsConstructor
public class ReconciliationController {

    private final ReconciliationService reconciliationService;

    @PostMapping("/run")
    public Result<ReconciliationTask> runReconciliation(
            @RequestHeader("X-User-Type") String userType,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate bizDate) {
        ensureAdmin(userType);
        if (bizDate == null) {
            bizDate = LocalDate.now().minusDays(1);
        }
        return Result.success(reconciliationService.runInternalRecon(bizDate));
    }

    @GetMapping("/tasks")
    public Result<Page<ReconciliationTask>> listTasks(
            @RequestHeader("X-User-Type") String userType,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        ensureAdmin(userType);
        return Result.success(reconciliationService.getTaskList(page, size));
    }

    @GetMapping("/tasks/{id}")
    public Result<Map<String, Object>> getTaskDetail(
            @RequestHeader("X-User-Type") String userType,
            @PathVariable Long id) {
        ensureAdmin(userType);
        ReconciliationTask task = reconciliationService.getTask(id);
        List<ReconciliationDetail> details = reconciliationService.getTaskDetails(id);
        Map<String, Object> result = new HashMap<>();
        result.put("task", task);
        result.put("details", details);
        return Result.success(result);
    }

    private void ensureAdmin(String userType) {
        if (!"ADMIN".equalsIgnoreCase(userType)) {
            throw new BizException(ResultCode.FORBIDDEN);
        }
    }
}
