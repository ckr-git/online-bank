package com.onlinebank.reporting.service;

import com.onlinebank.reporting.dto.*;

import java.time.LocalDate;
import java.util.List;

public interface ReportService {
    DashboardStatsVO getDashboardStats();
    List<TrendPointVO> getTransactionTrend(int days);
    List<TrendPointVO> getAccountGrowth(int days);
    OverdueStatsVO getOverdueStats();
    List<ProductRankVO> getProductRanking();
    void snapshotDailyBalance(LocalDate bizDate);
    void snapshotTransactionSummary(LocalDate bizDate);
}
