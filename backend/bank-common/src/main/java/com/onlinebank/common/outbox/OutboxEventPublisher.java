package com.onlinebank.common.outbox;

public interface OutboxEventPublisher {
    boolean publish(OutboxEvent event);
}
