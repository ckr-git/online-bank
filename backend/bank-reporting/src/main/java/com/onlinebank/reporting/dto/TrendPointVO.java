package com.onlinebank.reporting.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class TrendPointVO {
    private String date;
    private Long count;
    private BigDecimal totalAmount;
    private Long newAccounts;
}
