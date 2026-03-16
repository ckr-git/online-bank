package com.onlinebank.reporting.job;

import com.onlinebank.reporting.service.ReportService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Slf4j
@Component
@RequiredArgsConstructor
public class DailyBalanceSnapshotJob {

    private final ReportService reportService;

    @Scheduled(cron = "0 10 1 * * ?")
    public void execute() {
        LocalDate yesterday = LocalDate.now().minusDays(1);
        log.info("Starting daily balance snapshot for {}", yesterday);
        try {
            reportService.snapshotDailyBalance(yesterday);
            log.info("Daily balance snapshot completed for {}", yesterday);
        } catch (Exception e) {
            log.error("Daily balance snapshot failed for {}", yesterday, e);
        }
    }
}
