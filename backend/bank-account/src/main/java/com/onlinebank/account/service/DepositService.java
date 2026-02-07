package com.onlinebank.account.service;

import com.onlinebank.account.dto.DepositRequest;
import com.onlinebank.account.dto.DepositVO;
import java.util.List;

public interface DepositService {
    Long create(Long userId, DepositRequest request);
    List<DepositVO> listByUser(Long userId);
    DepositVO getById(Long userId, Long depositId);
    void withdraw(Long userId, Long depositId);
}
