package com.onlinebank.account.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.onlinebank.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_finance_holding")
public class FinanceHolding extends BaseEntity {
    @TableId
    private Long id;
    private Long userId;
    private Long accountId;
    private Long productId;
    private BigDecimal amount;
    private BigDecimal shares;
    private LocalDate buyDate;
    private Integer status;
}
