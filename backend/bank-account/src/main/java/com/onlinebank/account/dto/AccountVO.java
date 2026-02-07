package com.onlinebank.account.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class AccountVO {
    private Long id;
    private String accountNo;
    private Integer accountType;
    private BigDecimal balance;
    private Integer status;
}
