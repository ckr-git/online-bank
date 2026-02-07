package com.onlinebank.account.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class LoanVO {
    private Long id;
    private String loanNo;
    private Integer productType;
    private String productTypeName;
    private BigDecimal amount;
    private BigDecimal rate;
    private Integer term;
    private Integer repaymentMethod;
    private String repaymentMethodName;
    private Integer status;
    private String statusName;
    private LocalDate applyDate;
    private LocalDate approveDate;
    private BigDecimal totalInterest;
    private BigDecimal monthlyPayment;
}
