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
@TableName("t_credit_bill")
public class CreditBill extends BaseEntity {
    @TableId
    private Long id;
    private Long cardId;
    private String billMonth;
    private BigDecimal billAmount;
    private BigDecimal minPayment;
    private BigDecimal paidAmount;
    private LocalDate dueDate;
    private Integer status;
}
