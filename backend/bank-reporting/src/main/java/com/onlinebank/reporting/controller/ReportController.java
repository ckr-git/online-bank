package com.onlinebank.reporting.controller;

import com.onlinebank.common.result.Result;
import com.onlinebank.reporting.dto.*;
import com.onlinebank.reporting.service.ReportJobService;
import com.onlinebank.reporting.service.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin/reporting")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;
    private final ReportJobService reportJobService;

    @GetMapping("/dashboard-stats")
    public Result<DashboardStatsVO> getDashboardStats() {
        return Result.success(reportService.getDashboardStats());
    }

    @GetMapping("/transaction-trend")
    public Result<List<TrendPointVO>> getTransactionTrend(@RequestParam(defaultValue = "30") int days) {
        return Result.success(reportService.getTransactionTrend(days));
    }

    @GetMapping("/account-growth")
    public Result<List<TrendPointVO>> getAccountGrowth(@RequestParam(defaultValue = "30") int days) {
        return Result.success(reportService.getAccountGrowth(days));
    }

    @GetMapping("/overdue-stats")
    public Result<OverdueStatsVO> getOverdueStats() {
        return Result.success(reportService.getOverdueStats());
    }

    @GetMapping("/product-ranking")
    public Result<List<ProductRankVO>> getProductRanking() {
        return Result.success(reportService.getProductRanking());
    }

    @PostMapping("/export")
    public Result<Long> createExportJob(@RequestBody ExportRequest request,
                                        @RequestHeader(value = "X-User-Id", defaultValue = "0") Long userId) {
        return Result.success(reportJobService.createExportJob(request, userId));
    }

    @GetMapping("/export/{jobId}")
    public Result<ReportJobStatusVO> getExportJobStatus(@PathVariable Long jobId) {
        return Result.success(reportJobService.getJobStatus(jobId));
    }
}
