package com.onlinebank.risk.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class RiskRuleRequest {
    @NotBlank(message = "规则编码不能为空")
    private String ruleCode;

    @NotBlank(message = "规则名称不能为空")
    private String ruleName;

    @NotBlank(message = "规则类型不能为空")
    private String ruleType;

    @NotBlank(message = "业务类型不能为空")
    private String bizType;

    private String conditionExpr;
    private BigDecimal threshold;

    @NotBlank(message = "动作不能为空")
    private String action;

    @NotNull(message = "优先级不能为空")
    private Integer priority;
}
