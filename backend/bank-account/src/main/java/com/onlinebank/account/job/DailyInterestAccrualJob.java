package com.onlinebank.account.job;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.onlinebank.account.entity.Deposit;
import com.onlinebank.account.entity.JobExecutionLog;
import com.onlinebank.account.mapper.DepositMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class DailyInterestAccrualJob extends AbstractScheduledJob {

    private final DepositMapper depositMapper;

    @Scheduled(cron = "0 0 2 * * ?")
    @SchedulerLock(name = "dailyInterestAccrual", lockAtMostFor = "PT1H", lockAtLeastFor = "PT1M")
    public void execute() {
        JobExecutionLog logEntry = startLog("dailyInterestAccrual");
        try {
            List<Deposit> activeDeposits = depositMapper.selectList(
                    new LambdaQueryWrapper<Deposit>()
                            .eq(Deposit::getStatus, 1));

            int processed = 0;
            for (Deposit deposit : activeDeposits) {
                BigDecimal dailyInterest = deposit.getAmount()
                        .multiply(deposit.getRate())
                        .divide(BigDecimal.valueOf(365), 6, RoundingMode.HALF_UP);
                log.debug("Interest accrual: depositId={}, amount={}, rate={}, dailyInterest={}",
                        deposit.getId(), deposit.getAmount(), deposit.getRate(), dailyInterest);
                processed++;
            }
            completeLog(logEntry, processed);
        } catch (Exception e) {
            failLog(logEntry, e.getMessage());
        }
    }
}
