package com.onlinebank.risk.controller;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.onlinebank.common.audit.Audited;
import com.onlinebank.common.exception.BizException;
import com.onlinebank.common.result.Result;
import com.onlinebank.common.result.ResultCode;
import com.onlinebank.common.trace.TraceContext;
import com.onlinebank.risk.dto.RiskEvaluateRequest;
import com.onlinebank.risk.dto.RiskEvaluateResponse;
import com.onlinebank.risk.entity.RiskDecision;
import com.onlinebank.risk.service.RiskEngine;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.Collections;
import java.util.List;

@RestController
@RequestMapping("/api/v1/risk")
@RequiredArgsConstructor
public class RiskCheckController {

    private final RiskEngine riskEngine;
    private final ObjectMapper objectMapper;

    @Audited(action = "RISK_EVALUATE", resourceType = "RISK")
    @PostMapping("/evaluate")
    public Result<RiskEvaluateResponse> evaluate(
            @RequestHeader(value = "X-User-Id", required = false) Long userId,
            @RequestBody @Valid RiskEvaluateRequest request) {
        if (request.getUserId() == null) {
            request.setUserId(userId);
        }
        if (request.getUserId() == null) {
            throw new BizException(ResultCode.BAD_REQUEST);
        }
        if (!StringUtils.hasText(request.getRequestId())) {
            request.setRequestId(StringUtils.hasText(TraceContext.getRequestId())
                    ? TraceContext.getRequestId() : TraceContext.generateId());
        }
        RiskDecision decision = riskEngine.evaluate(request);

        RiskEvaluateResponse response = new RiskEvaluateResponse();
        response.setDecisionId(decision.getId());
        response.setDecision(decision.getDecision());
        response.setScore(decision.getScore());
        response.setMatchedRules(parseMatchedRules(decision.getMatchedRules()));
        return Result.success(response);
    }

    private List<String> parseMatchedRules(String matchedRules) {
        if (!StringUtils.hasText(matchedRules)) return Collections.emptyList();
        try { return objectMapper.readValue(matchedRules, new TypeReference<>() {}); }
        catch (IOException e) { return Collections.emptyList(); }
    }
}
