package com.onlinebank.account.job;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.onlinebank.account.entity.Account;
import com.onlinebank.account.entity.JobExecutionLog;
import com.onlinebank.account.entity.Loan;
import com.onlinebank.account.entity.RepaymentPlan;
import com.onlinebank.account.mapper.AccountMapper;
import com.onlinebank.account.mapper.LoanMapper;
import com.onlinebank.account.mapper.RepaymentPlanMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class RepaymentAutoDebitJob extends AbstractScheduledJob {

    private final RepaymentPlanMapper repaymentPlanMapper;
    private final LoanMapper loanMapper;
    private final AccountMapper accountMapper;
    private final TransactionTemplate transactionTemplate;

    @Scheduled(cron = "0 0 8 * * ?")
    @SchedulerLock(name = "repaymentAutoDebit", lockAtMostFor = "PT30M", lockAtLeastFor = "PT1M")
    public void execute() {
        JobExecutionLog logEntry = startLog("repaymentAutoDebit");
        try {
            LocalDate today = LocalDate.now();
            int processed = 0;

            List<RepaymentPlan> duePlans = repaymentPlanMapper.selectList(
                    new LambdaQueryWrapper<RepaymentPlan>()
                            .eq(RepaymentPlan::getDueDate, today)
                            .eq(RepaymentPlan::getStatus, 1));

            for (RepaymentPlan plan : duePlans) {
                try {
                    Boolean success = transactionTemplate.execute(tx -> {
                        Loan loan = loanMapper.selectById(plan.getLoanId());
                        if (loan == null) return false;

                        Account account = accountMapper.selectOne(
                                new LambdaQueryWrapper<Account>()
                                        .eq(Account::getUserId, loan.getUserId())
                                        .eq(Account::getAccountType, 1)
                                        .eq(Account::getStatus, 1)
                                        .last("LIMIT 1"));
                        if (account == null) return false;

                        int rows = accountMapper.deductBalance(account.getId(), plan.getTotalAmount());
                        if (rows == 0) {
                            log.warn("Insufficient balance for auto debit: loanId={}, planId={}, userId={}",
                                    loan.getId(), plan.getId(), loan.getUserId());
                            return false;
                        }

                        plan.setStatus(2);
                        plan.setPaidDate(today);
                        repaymentPlanMapper.updateById(plan);

                        long unpaidCount = repaymentPlanMapper.selectCount(
                                new LambdaQueryWrapper<RepaymentPlan>()
                                        .eq(RepaymentPlan::getLoanId, loan.getId())
                                        .ne(RepaymentPlan::getStatus, 2));
                        if (unpaidCount == 0) {
                            loan.setStatus(3);
                            loanMapper.updateById(loan);
                        }
                        return true;
                    });
                    if (Boolean.TRUE.equals(success)) {
                        processed++;
                    }
                } catch (Exception e) {
                    log.error("Failed auto debit for plan {}: {}", plan.getId(), e.getMessage());
                }
            }
            completeLog(logEntry, processed);
        } catch (Exception e) {
            failLog(logEntry, e.getMessage());
        }
    }
}
