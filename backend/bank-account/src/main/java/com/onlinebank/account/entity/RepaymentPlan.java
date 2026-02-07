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
@TableName("t_repayment_plan")
public class RepaymentPlan extends BaseEntity {
    @TableId
    private Long id;
    private Long loanId;
    private Integer period;
    private BigDecimal principal;
    private BigDecimal interest;
    private BigDecimal totalAmount;
    private BigDecimal remainingPrincipal;
    private LocalDate dueDate;
    private LocalDate paidDate;
    private Integer status;
}
