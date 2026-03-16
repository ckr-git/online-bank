package com.onlinebank.account.saga;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.onlinebank.account.entity.Loan;
import com.onlinebank.account.entity.RepaymentPlan;
import com.onlinebank.account.mapper.LoanMapper;
import com.onlinebank.account.mapper.RepaymentPlanMapper;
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
@RocketMQMessageListener(topic = "saga.repayment.update", consumerGroup = "saga-repayment-update-group")
public class LoanRepaymentUpdateHandler implements RocketMQListener<String>, SagaEventListener {

    private final LoanMapper loanMapper;
    private final RepaymentPlanMapper repaymentPlanMapper;
    private final SagaStepDispatcher sagaStepDispatcher;

    @Override
    public String sagaType() { return "LOAN_REPAYMENT"; }

    @Override
    public String stepName() { return "UPDATE_LOAN_STATUS"; }

    @Override
    public Map<String, Object> execute(Long sagaInstanceId, Integer stepOrder, Map<String, Object> payload) {
        Long loanId = ((Number) payload.get("loanId")).longValue();
        Long planId = ((Number) payload.get("planId")).longValue();
        Loan loan = loanMapper.selectForUpdate(loanId);
        RepaymentPlan plan = repaymentPlanMapper.selectForUpdate(planId);
        if (loan == null || plan == null) {
            throw new RuntimeException("Loan or plan not found");
        }

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("loanId", loanId);
        response.put("planId", planId);
        response.put("previousLoanStatus", loan.getStatus());
        response.put("previousPlanStatus", plan.getStatus());

        plan.setStatus(2);
        plan.setPaidDate(LocalDate.now());
        repaymentPlanMapper.updateById(plan);

        long unpaidCount = repaymentPlanMapper.selectCount(
                new LambdaQueryWrapper<RepaymentPlan>()
                        .eq(RepaymentPlan::getLoanId, loanId)
                        .eq(RepaymentPlan::getStatus, 1));
        if (unpaidCount == 0) {
            loan.setStatus(3);
            loanMapper.updateById(loan);
        }
        return response;
    }

    @Override
    public Map<String, Object> compensate(Long sagaInstanceId, Integer stepOrder, Map<String, Object> payload) {
        Long loanId = ((Number) payload.get("loanId")).longValue();
        Long planId = ((Number) payload.get("planId")).longValue();
        Loan loan = loanMapper.selectForUpdate(loanId);
        RepaymentPlan plan = repaymentPlanMapper.selectForUpdate(planId);
        if (loan == null || plan == null) return Map.of();

        plan.setStatus(((Number) payload.get("previousPlanStatus")).intValue());
        plan.setPaidDate(null);
        repaymentPlanMapper.updateById(plan);

        loan.setStatus(((Number) payload.get("previousLoanStatus")).intValue());
        loanMapper.updateById(loan);
        return Map.of("compensated", true);
    }

    @Override
    public void onMessage(String message) {
        sagaStepDispatcher.dispatch(this, message);
    }
}
