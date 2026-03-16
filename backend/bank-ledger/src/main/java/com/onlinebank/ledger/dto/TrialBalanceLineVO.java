package com.onlinebank.ledger.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class TrialBalanceLineVO {
    private String accountCode;
    private String accountName;
    private String accountType;
    private BigDecimal debitTotal;
    private BigDecimal creditTotal;
    private BigDecimal balance;
}
