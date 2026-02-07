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
@TableName("t_deposit")
public class Deposit extends BaseEntity {
    @TableId
    private Long id;
    private Long userId;
    private Long accountId;
    private BigDecimal amount;
    private Integer term;
    private BigDecimal rate;
    private LocalDate startDate;
    private LocalDate endDate;
    private Integer status;
}
