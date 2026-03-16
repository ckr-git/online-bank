package com.onlinebank.account.client.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class RiskEvaluateResponse {
    private Long decisionId;
    private String decision;
    private BigDecimal score;
    private List<String> matchedRules;
}
