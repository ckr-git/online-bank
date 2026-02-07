package com.onlinebank.account.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class CreditCardVO {
    private Long id;
    private String cardNo;
    private Integer cardType;
    private String cardTypeName;
    private BigDecimal creditLimit;
    private BigDecimal availableLimit;
    private BigDecimal usedLimit;
    private Integer billDay;
    private Integer dueDay;
    private Integer status;
    private String statusName;
    private LocalDate applyDate;
    private LocalDate approveDate;
}
