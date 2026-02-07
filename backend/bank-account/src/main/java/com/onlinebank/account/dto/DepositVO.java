package com.onlinebank.account.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class DepositVO {
    private Long id;
    private Long accountId;
    private String accountNo;
    private BigDecimal amount;
    private Integer term;
    private BigDecimal rate;
    private LocalDate startDate;
    private LocalDate endDate;
    private Integer status;
    private BigDecimal expectedInterest;
}
