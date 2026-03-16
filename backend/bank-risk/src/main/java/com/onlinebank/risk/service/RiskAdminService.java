package com.onlinebank.risk.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.onlinebank.risk.dto.BlacklistRequest;
import com.onlinebank.risk.dto.RiskDecisionDetailResponse;
import com.onlinebank.risk.dto.RiskRuleRequest;
import com.onlinebank.risk.entity.RiskBlacklist;
import com.onlinebank.risk.entity.RiskDecision;
import com.onlinebank.risk.entity.RiskRule;

import java.time.LocalDateTime;

public interface RiskAdminService {
    RiskRule createRule(RiskRuleRequest request);
    RiskRule updateRule(Long id, RiskRuleRequest request);
    void updateRuleStatus(Long id, Integer status);
    Page<RiskRule> listRules(String bizType, int page, int size);
    RiskBlacklist addBlacklist(BlacklistRequest request);
    void removeBlacklist(Long id);
    Page<RiskBlacklist> listBlacklist(String type, int page, int size);
    Page<RiskDecision> listDecisions(Long userId, String bizType, String decision, LocalDateTime startDate, LocalDateTime endDate, int page, int size);
    RiskDecisionDetailResponse getDecisionDetail(Long id);
}
