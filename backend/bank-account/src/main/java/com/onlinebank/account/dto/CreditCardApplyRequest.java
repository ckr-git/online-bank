package com.onlinebank.account.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreditCardApplyRequest {
    @NotNull(message = "卡片类型不能为空")
    @Min(value = 1, message = "卡片类型无效")
    @Max(value = 3, message = "卡片类型无效")
    private Integer cardType;
}
