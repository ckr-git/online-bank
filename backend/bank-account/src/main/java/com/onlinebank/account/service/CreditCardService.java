package com.onlinebank.account.service;

import com.onlinebank.account.dto.*;
import java.util.List;

public interface CreditCardService {
    Long apply(Long userId, CreditCardApplyRequest request);
    List<CreditCardVO> listByUser(Long userId);
    CreditCardVO getById(Long userId, Long cardId);
    List<CreditBillVO> getBills(Long userId, Long cardId);
    void repay(Long userId, CreditRepayRequest request);
    void onApproved(String bizId);
    void onRejected(String bizId);
}
