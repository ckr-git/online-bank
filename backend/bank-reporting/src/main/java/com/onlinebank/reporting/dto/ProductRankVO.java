package com.onlinebank.reporting.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class ProductRankVO {
    private String productName;
    private BigDecimal totalAmount;
    private Long holderCount;
}
