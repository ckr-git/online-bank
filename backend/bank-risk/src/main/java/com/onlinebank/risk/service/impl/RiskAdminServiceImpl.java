package com.onlinebank.risk.service.impl;

import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.onlinebank.common.exception.BizException;
import com.onlinebank.common.result.ResultCode;
import com.onlinebank.risk.dto.BlacklistRequest;
import com.onlinebank.risk.dto.RiskDecisionDetailResponse;
import com.onlinebank.risk.dto.RiskRuleRequest;
import com.onlinebank.risk.entity.RiskBlacklist;
import com.onlinebank.risk.entity.RiskDecision;
import com.onlinebank.risk.entity.RiskFeatureSnapshot;
import com.onlinebank.risk.entity.RiskRule;
import com.onlinebank.risk.mapper.RiskBlacklistMapper;
import com.onlinebank.risk.mapper.RiskDecisionMapper;
import com.onlinebank.risk.mapper.RiskFeatureSnapshotMapper;
import com.onlinebank.risk.mapper.RiskRuleMapper;
import com.onlinebank.risk.service.BlacklistService;
import com.onlinebank.risk.service.RiskAdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class RiskAdminServiceImpl implements RiskAdminService {

    private final RiskRuleMapper riskRuleMapper;
    private final RiskBlacklistMapper riskBlacklistMapper;
    private final RiskDecisionMapper riskDecisionMapper;
    private final RiskFeatureSnapshotMapper riskFeatureSnapshotMapper;
    private final BlacklistService blacklistService;

    @Override
    @Transactional
    public RiskRule createRule(RiskRuleRequest request) {
        validateRuleCodeUnique(null, request.getRuleCode());
        RiskRule rule = new RiskRule();
        rule.setId(IdUtil.getSnowflakeNextId());
        rule.setRuleCode(request.getRuleCode());
        rule.setRuleName(request.getRuleName());
        rule.setRuleType(request.getRuleType());
        rule.setBizType(request.getBizType());
        rule.setConditionExpr(request.getConditionExpr());
        rule.setThreshold(request.getThreshold());
        rule.setAction(request.getAction());
        rule.setPriority(request.getPriority());
        rule.setStatus(1);
        rule.setDeleted(0);
        riskRuleMapper.insert(rule);
        return rule;
    }

    @Override
    @Transactional
    public RiskRule updateRule(Long id, RiskRuleRequest request) {
        RiskRule existing = riskRuleMapper.selectById(id);
        if (existing == null) {
            throw new BizException(ResultCode.RISK_RULE_NOT_FOUND);
        }
        validateRuleCodeUnique(id, request.getRuleCode());
        existing.setRuleCode(request.getRuleCode());
        existing.setRuleName(request.getRuleName());
        existing.setRuleType(request.getRuleType());
        existing.setBizType(request.getBizType());
        existing.setConditionExpr(request.getConditionExpr());
        existing.setThreshold(request.getThreshold());
        existing.setAction(request.getAction());
        existing.setPriority(request.getPriority());
        riskRuleMapper.updateById(existing);
        return existing;
    }

    @Override
    @Transactional
    public void updateRuleStatus(Long id, Integer status) {
        RiskRule rule = riskRuleMapper.selectById(id);
        if (rule == null) {
            throw new BizException(ResultCode.RISK_RULE_NOT_FOUND);
        }
        rule.setStatus(status);
        riskRuleMapper.updateById(rule);
    }

    @Override
    public Page<RiskRule> listRules(String bizType, int page, int size) {
        LambdaQueryWrapper<RiskRule> wrapper = new LambdaQueryWrapper<RiskRule>()
                .eq(StringUtils.hasText(bizType), RiskRule::getBizType, bizType)
                .orderByAsc(RiskRule::getPriority)
                .orderByAsc(RiskRule::getId);
        return riskRuleMapper.selectPage(new Page<>(page, size), wrapper);
    }

    @Override
    @Transactional
    public RiskBlacklist addBlacklist(BlacklistRequest request) {
        RiskBlacklist blacklist = new RiskBlacklist();
        blacklist.setType(request.getType());
        blacklist.setValue(request.getValue());
        blacklist.setReason(request.getReason());
        blacklist.setExpireAt(request.getExpireAt());
        return blacklistService.addToBlacklist(blacklist);
    }

    @Override
    @Transactional
    public void removeBlacklist(Long id) {
        blacklistService.removeFromBlacklist(id);
    }

    @Override
    public Page<RiskBlacklist> listBlacklist(String type, int page, int size) {
        LambdaQueryWrapper<RiskBlacklist> wrapper = new LambdaQueryWrapper<RiskBlacklist>()
                .eq(StringUtils.hasText(type), RiskBlacklist::getType, type)
                .orderByDesc(RiskBlacklist::getCreatedAt);
        return riskBlacklistMapper.selectPage(new Page<>(page, size), wrapper);
    }

    @Override
    public Page<RiskDecision> listDecisions(Long userId, String bizType, String decision,
                                             LocalDateTime startDate, LocalDateTime endDate, int page, int size) {
        LambdaQueryWrapper<RiskDecision> wrapper = new LambdaQueryWrapper<RiskDecision>()
                .eq(userId != null, RiskDecision::getUserId, userId)
                .eq(StringUtils.hasText(bizType), RiskDecision::getBizType, bizType)
                .eq(StringUtils.hasText(decision), RiskDecision::getDecision, decision)
                .ge(startDate != null, RiskDecision::getCreatedAt, startDate)
                .le(endDate != null, RiskDecision::getCreatedAt, endDate)
                .orderByDesc(RiskDecision::getCreatedAt);
        return riskDecisionMapper.selectPage(new Page<>(page, size), wrapper);
    }

    @Override
    public RiskDecisionDetailResponse getDecisionDetail(Long id) {
        RiskDecision decision = riskDecisionMapper.selectById(id);
        if (decision == null) {
            throw new BizException(ResultCode.DATA_NOT_FOUND);
        }
        RiskFeatureSnapshot snapshot = riskFeatureSnapshotMapper.selectOne(
                new LambdaQueryWrapper<RiskFeatureSnapshot>()
                        .eq(RiskFeatureSnapshot::getDecisionId, id)
                        .orderByDesc(RiskFeatureSnapshot::getCreatedAt)
                        .last("LIMIT 1"));
        RiskDecisionDetailResponse response = new RiskDecisionDetailResponse();
        response.setDecision(decision);
        response.setSnapshot(snapshot);
        return response;
    }

    private void validateRuleCodeUnique(Long excludeId, String ruleCode) {
        RiskRule existing = riskRuleMapper.selectOne(new LambdaQueryWrapper<RiskRule>()
                .eq(RiskRule::getRuleCode, ruleCode)
                .ne(excludeId != null, RiskRule::getId, excludeId)
                .last("LIMIT 1"));
        if (existing != null) {
            throw new BizException(ResultCode.RISK_RULE_CODE_EXISTS);
        }
    }
}
