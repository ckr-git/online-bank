package com.onlinebank.account.service;

import com.onlinebank.account.dto.FinanceBuyRequest;
import com.onlinebank.account.dto.FinanceHoldingVO;
import com.onlinebank.account.dto.FinanceProductVO;
import java.util.List;

public interface FinanceService {
    List<FinanceProductVO> listProducts();
    FinanceProductVO getProduct(Long productId);
    Long buy(Long userId, FinanceBuyRequest request);
    List<FinanceHoldingVO> listHoldings(Long userId);
    void redeem(Long userId, Long holdingId);
}
