package com.onlinebank.common.outbox;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@ConditionalOnMissingBean(value = OutboxEventPublisher.class, ignored = LoggingOutboxPublisher.class)
public class LoggingOutboxPublisher implements OutboxEventPublisher {

    @Override
    public boolean publish(OutboxEvent event) {
        log.info("[OutboxPublisher-NOOP] event={} aggregate={}/{} payload={}",
                event.getEventType(), event.getAggregateType(),
                event.getAggregateId(), event.getPayload());
        return true;
    }
}
