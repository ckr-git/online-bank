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
public class TransactionSummaryJob {

    private final ReportService reportService;

    @Scheduled(cron = "0 30 1 * * ?")
    public void execute() {
        LocalDate yesterday = LocalDate.now().minusDays(1);
        log.info("Starting transaction summary snapshot for {}", yesterday);
        try {
            reportService.snapshotTransactionSummary(yesterday);
            log.info("Transaction summary snapshot completed for {}", yesterday);
        } catch (Exception e) {
            log.error("Transaction summary snapshot failed for {}", yesterday, e);
        }
    }
}
