package com.onlinebank.ledger.reconciliation.job;

import com.onlinebank.ledger.reconciliation.service.ReconciliationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Slf4j
@Component
@RequiredArgsConstructor
public class ReconciliationJob {

    private final ReconciliationService reconciliationService;

    @Scheduled(cron = "0 0 2 * * ?")
    @SchedulerLock(name = "reconciliationJob", lockAtMostFor = "PT30M", lockAtLeastFor = "PT5M")
    public void runDailyReconciliation() {
        LocalDate bizDate = LocalDate.now().minusDays(1);
        log.info("Starting daily reconciliation for bizDate={}", bizDate);
        reconciliationService.runInternalRecon(bizDate);
    }
}
