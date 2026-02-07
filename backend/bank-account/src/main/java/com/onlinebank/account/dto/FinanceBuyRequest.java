package com.onlinebank.account.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class FinanceBuyRequest {
    @NotNull(message = "账户ID不能为空")
    private Long accountId;

    @NotNull(message = "产品ID不能为空")
    private Long productId;

    @NotNull(message = "购买金额不能为空")
    @DecimalMin(value = "1000", message = "最低购买金额1000元")
    private BigDecimal amount;
}
