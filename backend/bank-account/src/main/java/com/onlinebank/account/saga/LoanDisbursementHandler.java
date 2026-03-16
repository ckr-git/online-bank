package com.onlinebank.account.saga;

import com.onlinebank.account.entity.Loan;
import com.onlinebank.account.mapper.AccountMapper;
import com.onlinebank.account.mapper.LoanMapper;
import com.onlinebank.common.saga.SagaEventListener;
import com.onlinebank.common.saga.SagaStepDispatcher;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
@RocketMQMessageListener(topic = "saga.loan.credit", consumerGroup = "saga-loan-credit-group")
public class LoanDisbursementHandler implements RocketMQListener<String>, SagaEventListener {

    private final AccountMapper accountMapper;
    private final LoanMapper loanMapper;
    private final SagaStepDispatcher sagaStepDispatcher;

    @Override
    public String sagaType() { return "LOAN_DISBURSEMENT"; }

    @Override
    public String stepName() { return "CREDIT_CUSTOMER_ACCOUNT"; }

    @Override
    public Map<String, Object> execute(Long sagaInstanceId, Integer stepOrder, Map<String, Object> payload) {
        Long userId = ((Number) payload.get("userId")).longValue();
        BigDecimal amount = new BigDecimal(payload.get("amount").toString());
        Long accountId = ((Number) payload.get("accountId")).longValue();

        accountMapper.addBalance(accountId, amount);
        return Map.of("creditedAccountId", accountId, "amount", amount);
    }

    @Override
    public Map<String, Object> compensate(Long sagaInstanceId, Integer stepOrder, Map<String, Object> payload) {
        Long accountId = ((Number) payload.get("creditedAccountId")).longValue();
        BigDecimal amount = new BigDecimal(payload.get("amount").toString());
        accountMapper.deductBalance(accountId, amount);
        return Map.of("compensated", true);
    }

    @Override
    public void onMessage(String message) {
        sagaStepDispatcher.dispatch(this, message);
    }
}
