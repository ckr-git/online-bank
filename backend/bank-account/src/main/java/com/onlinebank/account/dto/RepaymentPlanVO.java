package com.onlinebank.account.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class RepaymentPlanVO {
    private Long id;
    private Long loanId;
    private Integer period;
    private BigDecimal principal;
    private BigDecimal interest;
    private BigDecimal totalAmount;
    private BigDecimal remainingPrincipal;
    private LocalDate dueDate;
    private LocalDate paidDate;
    private Integer status;
    private String statusName;
}
