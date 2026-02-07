package com.onlinebank.account.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class FinanceHoldingVO {
    private Long id;
    private Long productId;
    private String productCode;
    private String productName;
    private String riskLevelName;
    private BigDecimal amount;
    private BigDecimal shares;
    private LocalDate buyDate;
    private Integer status;
    private String statusName;
    private BigDecimal currentValue;
    private BigDecimal profit;
}
