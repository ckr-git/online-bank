package com.onlinebank.account.client.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class RiskEvaluateRequest {
    private String requestId;
    private String bizType;
    private String bizId;
    private Long userId;
    private BigDecimal amount;
    private String channel;
    private String ipAddress;
    private String deviceFingerprint;
}
