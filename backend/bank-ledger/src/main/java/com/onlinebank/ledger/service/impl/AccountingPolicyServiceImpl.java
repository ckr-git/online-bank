package com.onlinebank.ledger.service.impl;

import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.onlinebank.common.exception.BizException;
import com.onlinebank.common.result.ResultCode;
import com.onlinebank.ledger.dto.AccountingPolicyRequest;
import com.onlinebank.ledger.entity.AccountingPolicy;
import com.onlinebank.ledger.mapper.AccountingPolicyMapper;
import com.onlinebank.ledger.service.AccountingPolicyService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AccountingPolicyServiceImpl implements AccountingPolicyService {

    private final AccountingPolicyMapper accountingPolicyMapper;

    @Override
    public AccountingPolicy getPolicy(String bizType, String eventType) {
        AccountingPolicy policy = accountingPolicyMapper.findByBizTypeAndEventType(bizType, eventType);
        if (policy == null) {
            throw new BizException(ResultCode.LEDGER_POLICY_NOT_FOUND);
        }
        return policy;
    }

    @Override
    @Transactional
    public AccountingPolicy createPolicy(AccountingPolicyRequest request) {
        AccountingPolicy existing = accountingPolicyMapper.findByBizTypeAndEventType(request.getBizType(), request.getEventType());
        if (existing != null) {
            throw new BizException(ResultCode.LEDGER_POLICY_EXISTS);
        }
        AccountingPolicy policy = new AccountingPolicy();
        policy.setId(IdUtil.getSnowflakeNextId());
        policy.setBizType(request.getBizType());
        policy.setEventType(request.getEventType());
        policy.setDebitAccountCode(request.getDebitAccountCode());
        policy.setCreditAccountCode(request.getCreditAccountCode());
        policy.setDescription(request.getDescription());
        policy.setStatus(1);
        policy.setDeleted(0);
        accountingPolicyMapper.insert(policy);
        return policy;
    }

    @Override
    @Transactional
    public AccountingPolicy updatePolicy(Long id, AccountingPolicyRequest request) {
        AccountingPolicy policy = accountingPolicyMapper.selectById(id);
        if (policy == null) {
            throw new BizException(ResultCode.LEDGER_POLICY_NOT_FOUND);
        }
        policy.setBizType(request.getBizType());
        policy.setEventType(request.getEventType());
        policy.setDebitAccountCode(request.getDebitAccountCode());
        policy.setCreditAccountCode(request.getCreditAccountCode());
        policy.setDescription(request.getDescription());
        accountingPolicyMapper.updateById(policy);
        return policy;
    }

    @Override
    public Page<AccountingPolicy> listPolicies(int page, int size) {
        return accountingPolicyMapper.selectPage(new Page<>(page, size),
                new LambdaQueryWrapper<AccountingPolicy>().orderByAsc(AccountingPolicy::getBizType));
    }
}
