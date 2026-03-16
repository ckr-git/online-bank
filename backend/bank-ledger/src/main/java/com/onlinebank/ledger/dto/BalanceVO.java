package com.onlinebank.ledger.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class BalanceVO {
    private Long accountId;
    private String glAccountCode;
    private String glAccountName;
    private BigDecimal availableBalance;
    private BigDecimal frozenBalance;
}
