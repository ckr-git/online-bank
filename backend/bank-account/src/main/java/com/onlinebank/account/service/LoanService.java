package com.onlinebank.account.service;

import com.onlinebank.account.dto.LoanApplyRequest;
import com.onlinebank.account.dto.LoanVO;
import com.onlinebank.account.dto.RepaymentPlanVO;
import java.util.List;

public interface LoanService {
    Long apply(Long userId, LoanApplyRequest request);
    List<LoanVO> listByUser(Long userId);
    LoanVO getById(Long userId, Long loanId);
    List<RepaymentPlanVO> getRepaymentPlan(Long userId, Long loanId);
    void repay(Long userId, Long loanId, Long planId);
    void onApproved(String bizId);
    void onRejected(String bizId);
}
