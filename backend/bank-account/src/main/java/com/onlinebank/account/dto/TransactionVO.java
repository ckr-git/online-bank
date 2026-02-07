package com.onlinebank.account.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class TransactionVO {
    private Long id;
    private String txNo;
    private String fromAccount;
    private String toAccount;
    private BigDecimal amount;
    private Integer txType;
    private Integer status;
    private String remark;
    private LocalDateTime createdAt;
}
