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
@TableName("t_credit_card")
public class CreditCard extends BaseEntity {
    @TableId
    private Long id;
    private Long userId;
    private String cardNo;
    private Integer cardType;
    private BigDecimal creditLimit;
    private BigDecimal availableLimit;
    private Integer billDay;
    private Integer dueDay;
    private Integer status;
    private LocalDate applyDate;
    private LocalDate approveDate;
}
