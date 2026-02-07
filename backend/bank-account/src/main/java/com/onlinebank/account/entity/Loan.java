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
@TableName("t_loan")
public class Loan extends BaseEntity {
    @TableId
    private Long id;
    private Long userId;
    private String loanNo;
    private Integer productType;
    private BigDecimal amount;
    private BigDecimal rate;
    private Integer term;
    private Integer repaymentMethod;
    private Integer status;
    private LocalDate applyDate;
    private LocalDate approveDate;
}
