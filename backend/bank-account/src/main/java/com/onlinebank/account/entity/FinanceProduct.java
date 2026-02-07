package com.onlinebank.account.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.onlinebank.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_finance_product")
public class FinanceProduct extends BaseEntity {
    @TableId
    private Long id;
    private String productCode;
    private String productName;
    private Integer riskLevel;
    private Integer productType;
    private BigDecimal minAmount;
    private BigDecimal expectedRateMin;
    private BigDecimal expectedRateMax;
    private Integer term;
    private Integer status;
}
