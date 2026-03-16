package com.onlinebank.risk.service;

import com.onlinebank.risk.dto.RiskEvaluateRequest;
import com.onlinebank.risk.entity.RiskDecision;

public interface RiskEngine {
    RiskDecision evaluate(RiskEvaluateRequest request);
}
