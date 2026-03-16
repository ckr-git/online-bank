package com.onlinebank.risk.service;

import com.onlinebank.risk.entity.RiskBlacklist;

public interface BlacklistService {
    RiskBlacklist addToBlacklist(RiskBlacklist blacklist);
    void removeFromBlacklist(Long id);
    boolean isBlacklisted(String type, String value);
}
