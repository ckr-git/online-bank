package com.onlinebank.account.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class DepositRequest {
    @NotNull(message = "账户ID不能为空")
    private Long accountId;

    @NotNull(message = "存款金额不能为空")
    @DecimalMin(value = "100", message = "最低存款金额100元")
    private BigDecimal amount;

    @NotNull(message = "存款期限不能为空")
    @Min(value = 3, message = "存款期限最少3个月")
    @Max(value = 36, message = "存款期限最多36个月")
    private Integer term;
}
