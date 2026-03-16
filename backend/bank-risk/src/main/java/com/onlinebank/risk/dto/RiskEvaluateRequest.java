package com.onlinebank.risk.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class RiskEvaluateRequest {
    private String requestId;

    @NotBlank(message = "业务类型不能为空")
    private String bizType;

    @NotBlank(message = "业务ID不能为空")
    private String bizId;

    private Long userId;
    private BigDecimal amount;
    private String channel;
    private String ipAddress;
    private String deviceFingerprint;
}
