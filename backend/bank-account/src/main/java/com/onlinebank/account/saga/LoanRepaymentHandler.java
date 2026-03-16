package com.onlinebank.account.saga;

import com.onlinebank.account.mapper.AccountMapper;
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
@RocketMQMessageListener(topic = "saga.repayment.debit", consumerGroup = "saga-repayment-debit-group")
public class LoanRepaymentHandler implements RocketMQListener<String>, SagaEventListener {

    private final AccountMapper accountMapper;
    private final SagaStepDispatcher sagaStepDispatcher;

    @Override
    public String sagaType() { return "LOAN_REPAYMENT"; }

    @Override
    public String stepName() { return "DEBIT_CUSTOMER_ACCOUNT"; }

    @Override
    public Map<String, Object> execute(Long sagaInstanceId, Integer stepOrder, Map<String, Object> payload) {
        Long accountId = ((Number) payload.get("accountId")).longValue();
        BigDecimal amount = new BigDecimal(payload.get("amount").toString());

        int rows = accountMapper.deductBalance(accountId, amount);
        if (rows == 0) {
            throw new RuntimeException("INSUFFICIENT_BALANCE_FOR_REPAYMENT");
        }
        return Map.of("debitedAccountId", accountId, "amount", amount);
    }

    @Override
    public Map<String, Object> compensate(Long sagaInstanceId, Integer stepOrder, Map<String, Object> payload) {
        Long accountId = ((Number) payload.get("debitedAccountId")).longValue();
        BigDecimal amount = new BigDecimal(payload.get("amount").toString());
        accountMapper.addBalance(accountId, amount);
        return Map.of("compensated", true);
    }

    @Override
    public void onMessage(String message) {
        sagaStepDispatcher.dispatch(this, message);
    }
}
