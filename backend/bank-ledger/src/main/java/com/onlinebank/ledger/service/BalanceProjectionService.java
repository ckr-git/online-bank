package com.onlinebank.ledger.service;

import com.onlinebank.ledger.dto.BalanceVO;

import java.util.List;

public interface BalanceProjectionService {
    List<BalanceVO> getAccountBalances(Long accountId);
    void initializeProjection(Long accountId, Long glAccountId);
}
