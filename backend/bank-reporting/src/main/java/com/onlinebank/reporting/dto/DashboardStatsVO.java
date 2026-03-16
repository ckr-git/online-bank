package com.onlinebank.reporting.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class DashboardStatsVO {
    private Long pendingApprovals;
    private Long todayTxCount;
    private Long todayNewAccounts;
    private Long overdueCount;
    private BigDecimal todayTxAmount;
}
