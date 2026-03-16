package com.onlinebank.ledger.service.impl;

import com.onlinebank.ledger.dto.BalanceVO;
import com.onlinebank.ledger.entity.BalanceProjection;
import com.onlinebank.ledger.entity.GlAccount;
import com.onlinebank.ledger.mapper.BalanceProjectionMapper;
import com.onlinebank.ledger.mapper.GlAccountMapper;
import com.onlinebank.ledger.service.BalanceProjectionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BalanceProjectionServiceImpl implements BalanceProjectionService {

    private final BalanceProjectionMapper balanceProjectionMapper;
    private final GlAccountMapper glAccountMapper;

    @Override
    public List<BalanceVO> getAccountBalances(Long accountId) {
        List<BalanceProjection> projections = balanceProjectionMapper.findByAccountId(accountId);
        List<BalanceVO> result = new ArrayList<>();
        for (BalanceProjection bp : projections) {
            BalanceVO vo = new BalanceVO();
            vo.setAccountId(bp.getAccountId());
            GlAccount glAccount = glAccountMapper.selectById(bp.getGlAccountId());
            if (glAccount != null) {
                vo.setGlAccountCode(glAccount.getAccountCode());
                vo.setGlAccountName(glAccount.getAccountName());
            }
            vo.setAvailableBalance(bp.getAvailableBalance());
            vo.setFrozenBalance(bp.getFrozenBalance());
            result.add(vo);
        }
        return result;
    }

    @Override
    public void initializeProjection(Long accountId, Long glAccountId) {
        balanceProjectionMapper.initializeProjection(accountId, glAccountId);
    }
}
