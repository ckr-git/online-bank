package com.onlinebank.ledger.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.onlinebank.ledger.dto.AccountingPolicyRequest;
import com.onlinebank.ledger.entity.AccountingPolicy;

public interface AccountingPolicyService {
    AccountingPolicy getPolicy(String bizType, String eventType);
    AccountingPolicy createPolicy(AccountingPolicyRequest request);
    AccountingPolicy updatePolicy(Long id, AccountingPolicyRequest request);
    Page<AccountingPolicy> listPolicies(int page, int size);
}
