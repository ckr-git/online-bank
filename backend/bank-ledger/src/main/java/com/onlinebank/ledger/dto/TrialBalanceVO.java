package com.onlinebank.ledger.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class TrialBalanceVO {
    private List<TrialBalanceLineVO> lines;
    private BigDecimal totalDebit;
    private BigDecimal totalCredit;
    private boolean balanced;
}
