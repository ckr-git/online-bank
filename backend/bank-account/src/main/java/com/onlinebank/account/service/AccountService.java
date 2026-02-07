package com.onlinebank.account.service;

import com.onlinebank.account.dto.AccountVO;
import com.onlinebank.account.dto.TransactionVO;
import java.util.List;

public interface AccountService {
    List<AccountVO> listByUserId(Long userId);
    AccountVO getById(Long userId, Long id);
    List<TransactionVO> listTransactions(Long userId, Long accountId, int page, int size);
}
