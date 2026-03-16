package com.onlinebank.account.job;

import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.onlinebank.account.entity.JobExecutionLog;
import com.onlinebank.account.entity.Loan;
import com.onlinebank.account.entity.RepaymentPlan;
import com.onlinebank.account.mapper.LoanMapper;
import com.onlinebank.account.mapper.RepaymentPlanMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class RepaymentPlanGenerationJob extends AbstractScheduledJob {

    private final LoanMapper loanMapper;
    private final RepaymentPlanMapper repaymentPlanMapper;
    private final TransactionTemplate transactionTemplate;

    @Scheduled(cron = "0 */5 * * * ?")
    @SchedulerLock(name = "repaymentPlanGeneration", lockAtMostFor = "PT10M", lockAtLeastFor = "PT30S")
    public void execute() {
        JobExecutionLog logEntry = startLog("repaymentPlanGeneration");
        try {
            int processed = 0;

            List<Loan> activeLoans = loanMapper.selectList(
                    new LambdaQueryWrapper<Loan>()
                            .eq(Loan::getStatus, 2));

            for (Loan loan : activeLoans) {
                long planCount = repaymentPlanMapper.selectCount(
                        new LambdaQueryWrapper<RepaymentPlan>()
                                .eq(RepaymentPlan::getLoanId, loan.getId()));
                if (planCount > 0) continue;

                try {
                    transactionTemplate.executeWithoutResult(tx ->
                            generatePlans(loan));
                    processed++;
                } catch (Exception e) {
                    log.error("Failed to generate repayment plan for loan {}: {}", loan.getId(), e.getMessage());
                }
            }
            completeLog(logEntry, processed);
        } catch (Exception e) {
            failLog(logEntry, e.getMessage());
        }
    }

    private void generatePlans(Loan loan) {
        int term = loan.getTerm();
        BigDecimal principal = loan.getAmount();
        BigDecimal monthlyRate = loan.getRate().divide(BigDecimal.valueOf(12), 10, RoundingMode.HALF_UP);
        LocalDate startDate = loan.getApproveDate() != null ? loan.getApproveDate() : LocalDate.now();
        BigDecimal remaining = principal;

        for (int period = 1; period <= term; period++) {
            BigDecimal periodPrincipal;
            BigDecimal periodInterest;

            switch (loan.getRepaymentMethod()) {
                case 1 -> {
                    // Equal installments (annuity)
                    BigDecimal factor = monthlyRate.add(BigDecimal.ONE).pow(term);
                    BigDecimal monthlyPayment = principal.multiply(monthlyRate).multiply(factor)
                            .divide(factor.subtract(BigDecimal.ONE), 2, RoundingMode.HALF_UP);
                    periodInterest = remaining.multiply(monthlyRate).setScale(2, RoundingMode.HALF_UP);
                    periodPrincipal = monthlyPayment.subtract(periodInterest);
                    if (period == term) {
                        periodPrincipal = remaining;
                    }
                }
                case 2 -> {
                    // Equal principal
                    periodPrincipal = principal.divide(BigDecimal.valueOf(term), 2, RoundingMode.HALF_UP);
                    periodInterest = remaining.multiply(monthlyRate).setScale(2, RoundingMode.HALF_UP);
                    if (period == term) {
                        periodPrincipal = remaining;
                    }
                }
                default -> {
                    // Interest first, principal last
                    periodInterest = remaining.multiply(monthlyRate).setScale(2, RoundingMode.HALF_UP);
                    periodPrincipal = period == term ? remaining : BigDecimal.ZERO;
                }
            }

            remaining = remaining.subtract(periodPrincipal);

            RepaymentPlan plan = new RepaymentPlan();
            plan.setId(IdUtil.getSnowflakeNextId());
            plan.setLoanId(loan.getId());
            plan.setPeriod(period);
            plan.setPrincipal(periodPrincipal);
            plan.setInterest(periodInterest);
            plan.setTotalAmount(periodPrincipal.add(periodInterest));
            plan.setRemainingPrincipal(remaining.max(BigDecimal.ZERO));
            plan.setDueDate(startDate.plusMonths(period));
            plan.setStatus(1);
            plan.setDeleted(0);
            repaymentPlanMapper.insert(plan);
        }

        log.info("Generated {} repayment plans for loan {}", term, loan.getId());
    }
}
