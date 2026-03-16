package com.onlinebank.account.saga;

import com.onlinebank.account.entity.Loan;
import com.onlinebank.account.mapper.LoanMapper;
import com.onlinebank.common.saga.SagaEventListener;
import com.onlinebank.common.saga.SagaStepDispatcher;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
@RocketMQMessageListener(topic = "saga.loan.create", consumerGroup = "saga-loan-create-group")
public class LoanCreateStepHandler implements RocketMQListener<String>, SagaEventListener {

    private final LoanMapper loanMapper;
    private final SagaStepDispatcher sagaStepDispatcher;

    @Override
    public String sagaType() { return "LOAN_DISBURSEMENT"; }

    @Override
    public String stepName() { return "CREATE_LOAN_RECORD"; }

    @Override
    public Map<String, Object> execute(Long sagaInstanceId, Integer stepOrder, Map<String, Object> payload) {
        Long loanId = ((Number) payload.get("loanId")).longValue();
        Loan loan = loanMapper.selectForUpdate(loanId);
        if (loan == null) {
            throw new RuntimeException("Loan not found: " + loanId);
        }

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("loanId", loan.getId());
        response.put("previousStatus", loan.getStatus());

        loan.setStatus(2);
        loan.setApproveDate(LocalDate.now());
        loanMapper.updateById(loan);
        return response;
    }

    @Override
    public Map<String, Object> compensate(Long sagaInstanceId, Integer stepOrder, Map<String, Object> payload) {
        Long loanId = ((Number) payload.get("loanId")).longValue();
        Loan loan = loanMapper.selectForUpdate(loanId);
        if (loan == null) return Map.of();

        Integer previousStatus = payload.get("previousStatus") != null
                ? ((Number) payload.get("previousStatus")).intValue() : 1;
        loan.setStatus(previousStatus);
        loan.setApproveDate(null);
        loanMapper.updateById(loan);
        return Map.of("compensated", true);
    }

    @Override
    public void onMessage(String message) {
        sagaStepDispatcher.dispatch(this, message);
    }
}
