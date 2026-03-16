package com.onlinebank.common.metrics;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicInteger;

@Component
public class BusinessMetrics {

    private final MeterRegistry meterRegistry;
    private final AtomicInteger reconciliationDiffCount = new AtomicInteger(0);
    private final ConcurrentMap<String, Counter> transactionCounters = new ConcurrentHashMap<>();
    private final ConcurrentMap<String, Counter> riskCounters = new ConcurrentHashMap<>();
    private final ConcurrentMap<String, Timer> jobTimers = new ConcurrentHashMap<>();

    public BusinessMetrics(MeterRegistry meterRegistry) {
        this.meterRegistry = meterRegistry;
        Gauge.builder("bank.reconciliation.diff.count", reconciliationDiffCount, AtomicInteger::get)
                .description("Current reconciliation difference count")
                .register(meterRegistry);
    }

    public void incrementTransaction(String type, String status) {
        String safeType = safeTag(type);
        String safeStatus = safeTag(status);
        String key = safeType + "|" + safeStatus;
        transactionCounters.computeIfAbsent(key, k -> Counter.builder("bank.transaction.total")
                .tag("type", safeType)
                .tag("status", safeStatus)
                .register(meterRegistry)).increment();
    }

    public void incrementRiskCheck(String decision) {
        String safeDecision = safeTag(decision);
        riskCounters.computeIfAbsent(safeDecision, k -> Counter.builder("bank.risk.check.total")
                .tag("decision", safeDecision)
                .register(meterRegistry)).increment();
    }

    public void recordJobExecution(String jobName, Duration duration) {
        String safeJobName = safeTag(jobName);
        jobTimers.computeIfAbsent(safeJobName, k -> Timer.builder("bank.job.execution")
                .tag("jobName", safeJobName)
                .register(meterRegistry)).record(duration);
    }

    public void setReconciliationDiffCount(int diffCount) {
        reconciliationDiffCount.set(Math.max(diffCount, 0));
    }

    private String safeTag(String value) {
        return value == null || value.isBlank() ? "unknown" : value;
    }
}
