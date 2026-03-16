package com.onlinebank.ledger.saga;

import com.onlinebank.common.saga.SagaStepDispatcher;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
@RocketMQMessageListener(topic = "saga.repayment.ledger", consumerGroup = "saga-ledger-repayment-group")
public class RepaymentLedgerStepHandler implements RocketMQListener<String> {

    private final LedgerPostStepHandler delegate;
    private final SagaStepDispatcher sagaStepDispatcher;

    @Override
    public void onMessage(String message) {
        sagaStepDispatcher.dispatch(delegate, message);
    }
}
