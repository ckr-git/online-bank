package com.onlinebank.ledger.reconciliation.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("t_reconciliation_detail")
public class ReconciliationDetail {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long taskId;
    private Long accountId;
    private String accountNo;
    private BigDecimal operationalBalance;
    private BigDecimal ledgerBalance;
    private BigDecimal diffAmount;
    private String status;
    private String resolution;
    private LocalDateTime createdAt;
}
