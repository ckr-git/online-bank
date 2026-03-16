package com.onlinebank.account.job;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.onlinebank.account.entity.JobExecutionLog;
import com.onlinebank.account.entity.RepaymentPlan;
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
public class LoanOverdueCheckJob extends AbstractScheduledJob {

    private final RepaymentPlanMapper repaymentPlanMapper;
    private final TransactionTemplate transactionTemplate;

    @Scheduled(cron = "0 30 0 * * ?")
    @SchedulerLock(name = "loanOverdueCheck", lockAtMostFor = "PT30M", lockAtLeastFor = "PT1M")
    public void execute() {
        JobExecutionLog logEntry = startLog("loanOverdueCheck");
        try {
            LocalDate today = LocalDate.now();
            int processed = 0;

            List<RepaymentPlan> overduePlans = repaymentPlanMapper.selectList(
                    new LambdaQueryWrapper<RepaymentPlan>()
                            .lt(RepaymentPlan::getDueDate, today)
                            .eq(RepaymentPlan::getStatus, 1));

            for (RepaymentPlan plan : overduePlans) {
                try {
                    transactionTemplate.executeWithoutResult(tx -> {
                        plan.setStatus(3);
                        repaymentPlanMapper.updateById(plan);
                    });
                    processed++;
                } catch (Exception e) {
                    log.error("Failed to process overdue plan {}: {}", plan.getId(), e.getMessage());
                }
            }
            completeLog(logEntry, processed);
        } catch (Exception e) {
            failLog(logEntry, e.getMessage());
        }
    }
}
