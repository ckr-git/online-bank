package com.onlinebank.account.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class LoanApplyRequest {
    @NotNull(message = "贷款产品类型不能为空")
    @Min(value = 1, message = "产品类型无效")
    @Max(value = 3, message = "产品类型无效")
    private Integer productType;

    @NotNull(message = "贷款金额不能为空")
    @DecimalMin(value = "10000", message = "最低贷款金额1万元")
    private BigDecimal amount;

    @NotNull(message = "贷款期限不能为空")
    @Min(value = 1, message = "期限最少1个月")
    @Max(value = 360, message = "期限最长360个月")
    private Integer term;

    @NotNull(message = "还款方式不能为空")
    @Min(value = 1, message = "还款方式无效")
    @Max(value = 3, message = "还款方式无效")
    private Integer repaymentMethod;
}
