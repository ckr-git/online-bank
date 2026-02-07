package com.onlinebank.account.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class CreditBillVO {
    private Long id;
    private Long cardId;
    private String billMonth;
    private BigDecimal billAmount;
    private BigDecimal minPayment;
    private BigDecimal paidAmount;
    private BigDecimal unpaidAmount;
    private LocalDate dueDate;
    private Integer status;
    private String statusName;
}
