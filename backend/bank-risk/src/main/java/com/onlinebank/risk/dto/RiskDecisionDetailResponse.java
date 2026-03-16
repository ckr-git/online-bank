package com.onlinebank.risk.dto;

import com.onlinebank.risk.entity.RiskDecision;
import com.onlinebank.risk.entity.RiskFeatureSnapshot;
import lombok.Data;

@Data
public class RiskDecisionDetailResponse {
    private RiskDecision decision;
    private RiskFeatureSnapshot snapshot;
}
