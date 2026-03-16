package com.onlinebank.ledger.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("t_balance_projection")
public class BalanceProjection {
    private Long accountId;
    private Long glAccountId;
    private BigDecimal availableBalance;
    private BigDecimal frozenBalance;
    private Long version;
    private LocalDateTime updatedAt;
}
