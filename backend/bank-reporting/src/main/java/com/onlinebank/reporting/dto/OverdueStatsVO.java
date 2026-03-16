package com.onlinebank.reporting.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class OverdueStatsVO {
    private Long totalOverdue;
    private BigDecimal overdueAmount;
    private BigDecimal overdueRate;
}
