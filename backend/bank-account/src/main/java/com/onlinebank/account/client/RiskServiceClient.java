package com.onlinebank.account.client;

import com.onlinebank.account.client.dto.RiskEvaluateRequest;
import com.onlinebank.account.client.dto.RiskEvaluateResponse;
import com.onlinebank.common.result.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(
        name = "bank-risk",
        url = "${service.risk.url:http://localhost:8086}",
        fallbackFactory = RiskServiceFallbackFactory.class
)
public interface RiskServiceClient {
    @PostMapping("/api/v1/risk/evaluate")
    Result<RiskEvaluateResponse> evaluate(@RequestBody RiskEvaluateRequest request);
}
