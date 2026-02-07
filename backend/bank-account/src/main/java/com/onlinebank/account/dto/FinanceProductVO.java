package com.onlinebank.account.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class FinanceProductVO {
    private Long id;
    private String productCode;
    private String productName;
    private Integer riskLevel;
    private String riskLevelName;
    private Integer productType;
    private String productTypeName;
    private BigDecimal minAmount;
    private BigDecimal expectedRateMin;
    private BigDecimal expectedRateMax;
    private Integer term;
    private Integer status;
    private String statusName;
}
