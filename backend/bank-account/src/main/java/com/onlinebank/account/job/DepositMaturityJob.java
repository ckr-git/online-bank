package com.onlinebank.account.job;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.onlinebank.account.entity.Account;
import com.onlinebank.account.entity.Deposit;
import com.onlinebank.account.entity.JobExecutionLog;
import com.onlinebank.account.mapper.AccountMapper;
import com.onlinebank.account.mapper.DepositMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class DepositMaturityJob extends AbstractScheduledJob {

    private final DepositMapper depositMapper;
    private final AccountMapper accountMapper;
    private final TransactionTemplate transactionTemplate;

    @Scheduled(cron = "0 0 1 * * ?")
    @SchedulerLock(name = "depositMaturity", lockAtMostFor = "PT30M", lockAtLeastFor = "PT1M")
    public void execute() {
        JobExecutionLog logEntry = startLog("depositMaturity");
        try {
            LocalDate today = LocalDate.now();
            int processed = 0;

            List<Deposit> maturedDeposits = depositMapper.selectList(
                    new LambdaQueryWrapper<Deposit>()
                            .le(Deposit::getEndDate, today)
                            .eq(Deposit::getStatus, 1));

            for (Deposit deposit : maturedDeposits) {
                try {
                    transactionTemplate.executeWithoutResult(tx -> {
                        long days = ChronoUnit.DAYS.between(deposit.getStartDate(), deposit.getEndDate());
                        BigDecimal interest = deposit.getAmount()
                                .multiply(deposit.getRate())
                                .multiply(BigDecimal.valueOf(days))
                                .divide(BigDecimal.valueOf(365), 2, RoundingMode.HALF_UP);

                        BigDecimal totalReturn = deposit.getAmount().add(interest);
                        accountMapper.addBalance(deposit.getAccountId(), totalReturn);

                        deposit.setStatus(2);
                        depositMapper.updateById(deposit);

                        log.info("Deposit {} matured: principal={}, interest={}, total={}",
                                deposit.getId(), deposit.getAmount(), interest, totalReturn);
                    });
                    processed++;
                } catch (Exception e) {
                    log.error("Failed to process deposit maturity {}: {}", deposit.getId(), e.getMessage());
                }
            }
            completeLog(logEntry, processed);
        } catch (Exception e) {
            failLog(logEntry, e.getMessage());
        }
    }
}
