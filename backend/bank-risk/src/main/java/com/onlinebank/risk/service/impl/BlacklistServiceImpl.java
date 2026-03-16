package com.onlinebank.risk.service.impl;

import cn.hutool.core.util.IdUtil;
import com.onlinebank.common.exception.BizException;
import com.onlinebank.common.result.ResultCode;
import com.onlinebank.risk.entity.RiskBlacklist;
import com.onlinebank.risk.mapper.RiskBlacklistMapper;
import com.onlinebank.risk.service.BlacklistService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class BlacklistServiceImpl implements BlacklistService {

    private final RiskBlacklistMapper riskBlacklistMapper;

    @Override
    @Transactional
    public RiskBlacklist addToBlacklist(RiskBlacklist blacklist) {
        RiskBlacklist existing = riskBlacklistMapper.findByTypeAndValue(blacklist.getType(), blacklist.getValue());
        if (existing != null) {
            throw new BizException(ResultCode.RISK_BLACKLISTED);
        }
        blacklist.setId(IdUtil.getSnowflakeNextId());
        blacklist.setDeleted(0);
        riskBlacklistMapper.insert(blacklist);
        return blacklist;
    }

    @Override
    @Transactional
    public void removeFromBlacklist(Long id) {
        RiskBlacklist blacklist = riskBlacklistMapper.selectById(id);
        if (blacklist == null) {
            throw new BizException(ResultCode.DATA_NOT_FOUND);
        }
        riskBlacklistMapper.deleteById(id);
    }

    @Override
    public boolean isBlacklisted(String type, String value) {
        if (type == null || value == null || value.isBlank()) {
            return false;
        }
        return riskBlacklistMapper.findByTypeAndValue(type, value) != null;
    }
}
