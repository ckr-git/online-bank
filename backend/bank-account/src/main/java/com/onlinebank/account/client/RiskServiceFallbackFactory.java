package com.onlinebank.account.client;

import com.onlinebank.account.client.dto.RiskEvaluateResponse;
import com.onlinebank.common.result.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Slf4j
@Component
public class RiskServiceFallbackFactory implements FallbackFactory<RiskServiceClient> {
    @Override
    public RiskServiceClient create(Throwable cause) {
        log.warn("Risk service unavailable, failing closed to REVIEW: {}", cause.getMessage());
        return request -> {
            RiskEvaluateResponse response = new RiskEvaluateResponse();
            response.setDecision("REVIEW");
            response.setScore(BigDecimal.ZERO);
            response.setMatchedRules(List.of("RISK_SERVICE_UNAVAILABLE"));
            return Result.success(response);
        };
    }
}
