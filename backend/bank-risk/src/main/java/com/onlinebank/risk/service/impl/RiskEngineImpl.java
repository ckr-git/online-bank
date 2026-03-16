package com.onlinebank.risk.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.onlinebank.common.exception.BizException;
import com.onlinebank.common.idempotency.IdempotencyService;
import com.onlinebank.common.outbox.OutboxRepository;
import com.onlinebank.common.result.ResultCode;
import com.onlinebank.risk.dto.RiskEvaluateRequest;
import com.onlinebank.risk.entity.RiskDecision;
import com.onlinebank.risk.entity.RiskFeatureSnapshot;
import com.onlinebank.risk.entity.RiskRule;
import com.onlinebank.risk.mapper.RiskDecisionMapper;
import com.onlinebank.risk.mapper.RiskFeatureSnapshotMapper;
import com.onlinebank.risk.mapper.RiskRuleMapper;
import com.onlinebank.risk.service.BlacklistService;
import com.onlinebank.risk.service.RiskEngine;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class RiskEngineImpl implements RiskEngine {

    private static final BigDecimal REVIEW_SCORE = new BigDecimal("60.00");
    private static final BigDecimal BLOCK_SCORE = new BigDecimal("100.00");

    private final RiskRuleMapper riskRuleMapper;
    private final RiskDecisionMapper riskDecisionMapper;
    private final RiskFeatureSnapshotMapper riskFeatureSnapshotMapper;
    private final BlacklistService blacklistService;
    private final IdempotencyService idempotencyService;
    private final OutboxRepository outboxRepository;
    private final ObjectMapper objectMapper;

    @Override
    @Transactional
    public RiskDecision evaluate(RiskEvaluateRequest request) {
        if (request.getUserId() == null) {
            throw new BizException(ResultCode.BAD_REQUEST);
        }
        String idempotencyBizType = "RISK_" + request.getBizType();
        idempotencyService.check(idempotencyBizType, request.getRequestId());

        List<RiskRule> rules = riskRuleMapper.findActiveRulesByBizType(request.getBizType());
        Map<String, Object> features = buildFeatureSnapshot(request);
        List<String> matchedRules = new ArrayList<>();
        BigDecimal score = BigDecimal.ZERO;
        String decision = "PASS";

        for (RiskRule rule : rules) {
            if (!matches(rule, request, features)) {
                continue;
            }
            matchedRules.add(rule.getRuleCode());
            score = score.add(scoreForAction(rule.getAction()));
            decision = mergeDecision(decision, rule.getAction());
        }

        RiskDecision riskDecision = new RiskDecision();
        riskDecision.setRequestId(request.getRequestId());
        riskDecision.setUserId(request.getUserId());
        riskDecision.setBizType(request.getBizType());
        riskDecision.setBizId(request.getBizId());
        riskDecision.setScore(score.setScale(2, RoundingMode.HALF_UP));
        riskDecision.setDecision(decision);
        riskDecision.setMatchedRules(toJson(matchedRules, "[]"));
        riskDecision.setFeatureSnapshot(toJson(features, "{}"));
        riskDecision.setCreatedAt(LocalDateTime.now());
        riskDecisionMapper.insertDecision(riskDecision);

        RiskFeatureSnapshot snapshot = new RiskFeatureSnapshot();
        snapshot.setDecisionId(riskDecision.getId());
        snapshot.setFeatures(riskDecision.getFeatureSnapshot());
        snapshot.setCreatedAt(LocalDateTime.now());
        riskFeatureSnapshotMapper.insertSnapshot(snapshot);

        if ("BLOCK".equals(decision) || "REVIEW".equals(decision)) {
            outboxRepository.save("RISK_DECISION", riskDecision.getId().toString(),
                    "RISK_" + decision, riskDecision);
        }

        log.info("Risk evaluated: requestId={}, userId={}, bizType={}, decision={}, score={}",
                request.getRequestId(), request.getUserId(), request.getBizType(), decision, score);
        return idempotencyService.storeSuccess(request.getRequestId(), idempotencyBizType, request.getUserId(), riskDecision);
    }

    private Map<String, Object> buildFeatureSnapshot(RiskEvaluateRequest request) {
        Map<String, Object> features = new LinkedHashMap<>();
        LocalDateTime now = LocalDateTime.now();
        BigDecimal amount = request.getAmount() != null ? request.getAmount() : BigDecimal.ZERO;

        Long hourlyCount = riskDecisionMapper.countSince(request.getUserId(), request.getBizType(), now.minusHours(1));
        BigDecimal dailyAmount = riskDecisionMapper.sumAmountSince(request.getUserId(), request.getBizType(), now.with(LocalTime.MIN));
        BigDecimal monthlyAmount = riskDecisionMapper.sumAmountSince(request.getUserId(), request.getBizType(),
                now.with(TemporalAdjusters.firstDayOfMonth()).with(LocalTime.MIN));

        features.put("amount", amount);
        features.put("hourlyCount", (hourlyCount != null ? hourlyCount : 0L) + 1L);
        features.put("dailyAmount", (dailyAmount != null ? dailyAmount : BigDecimal.ZERO).add(amount));
        features.put("monthlyAmount", (monthlyAmount != null ? monthlyAmount : BigDecimal.ZERO).add(amount));
        features.put("channel", request.getChannel());
        features.put("ipAddress", request.getIpAddress());
        features.put("deviceFingerprint", request.getDeviceFingerprint());
        return features;
    }

    private boolean matches(RiskRule rule, RiskEvaluateRequest request, Map<String, Object> features) {
        JsonNode condition = readCondition(rule.getConditionExpr());
        String ruleType = rule.getRuleType();
        if ("HARD".equalsIgnoreCase(ruleType) || "GEO".equalsIgnoreCase(ruleType) || "DEVICE".equalsIgnoreCase(ruleType)) {
            String check = condition.path("check").asText("");
            return switch (check) {
                case "BLACKLIST" -> blacklistService.isBlacklisted("USER", String.valueOf(request.getUserId()));
                case "IP_BLACKLIST" -> blacklistService.isBlacklisted("IP", request.getIpAddress());
                case "DEVICE_BLACKLIST" -> blacklistService.isBlacklisted("DEVICE", request.getDeviceFingerprint());
                default -> false;
            };
        }
        String metric = condition.path("metric").asText();
        if (!StringUtils.hasText(metric)) {
            return false;
        }
        BigDecimal currentValue = toBigDecimal(features.get(metric));
        BigDecimal threshold = rule.getThreshold() != null ? rule.getThreshold() : BigDecimal.ZERO;
        return currentValue.compareTo(threshold) >= 0;
    }

    private JsonNode readCondition(String conditionExpr) {
        if (!StringUtils.hasText(conditionExpr)) {
            return objectMapper.createObjectNode();
        }
        try {
            return objectMapper.readTree(conditionExpr);
        } catch (JsonProcessingException e) {
            throw new BizException(ResultCode.RISK_EVALUATION_FAILED);
        }
    }

    private BigDecimal scoreForAction(String action) {
        if ("BLOCK".equalsIgnoreCase(action)) return BLOCK_SCORE;
        if ("REVIEW".equalsIgnoreCase(action)) return REVIEW_SCORE;
        return BigDecimal.ZERO;
    }

    private String mergeDecision(String current, String next) {
        if ("BLOCK".equalsIgnoreCase(current) || "BLOCK".equalsIgnoreCase(next)) return "BLOCK";
        if ("REVIEW".equalsIgnoreCase(current) || "REVIEW".equalsIgnoreCase(next)) return "REVIEW";
        return "PASS";
    }

    private BigDecimal toBigDecimal(Object value) {
        if (value == null) return BigDecimal.ZERO;
        if (value instanceof BigDecimal bd) return bd;
        if (value instanceof Number n) return BigDecimal.valueOf(n.doubleValue());
        try { return new BigDecimal(String.valueOf(value)); } catch (NumberFormatException e) { return BigDecimal.ZERO; }
    }

    private String toJson(Object value, String defaultValue) {
        try { return objectMapper.writeValueAsString(value); } catch (JsonProcessingException e) { return defaultValue; }
    }
}
