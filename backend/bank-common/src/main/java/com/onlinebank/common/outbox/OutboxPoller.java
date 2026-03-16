package com.onlinebank.common.outbox;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "bank.outbox.poller.enabled", havingValue = "true", matchIfMissing = false)
public class OutboxPoller {

    private static final int BATCH_SIZE = 100;

    private final OutboxEventMapper outboxEventMapper;
    private final OutboxEventPublisher outboxEventPublisher;

    @Scheduled(fixedDelay = 5000)
    @Transactional
    public void pollAndPublish() {
        List<OutboxEvent> events = outboxEventMapper.findPendingEvents(BATCH_SIZE);
        if (events.isEmpty()) {
            return;
        }
        log.debug("Polling {} pending outbox events", events.size());
        for (OutboxEvent event : events) {
            try {
                boolean sent = outboxEventPublisher.publish(event);
                if (sent) {
                    outboxEventMapper.markSent(event.getId());
                } else {
                    handleRetry(event, "Publisher returned false");
                }
            } catch (Exception e) {
                log.error("Failed to publish outbox event id={}", event.getId(), e);
                handleRetry(event, e.getMessage());
            }
        }
    }

    private void handleRetry(OutboxEvent event, String errorMessage) {
        if (event.getRetryCount() >= event.getMaxRetry()) {
            log.error("Outbox event id={} exceeded max retries, marking failed", event.getId());
            outboxEventMapper.markFailed(event.getId(), errorMessage);
        } else {
            outboxEventMapper.markForRetry(event.getId(), errorMessage);
        }
    }
}
