package com.onlinebank.common.outbox;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnClass(RocketMQTemplate.class)
@ConditionalOnProperty(name = "rocketmq.name-server")
public class RocketMqOutboxPublisher implements OutboxEventPublisher {

    private final RocketMQTemplate rocketMQTemplate;

    @Override
    public boolean publish(OutboxEvent event) {
        String topic = event.getEventType();
        String keys = event.getAggregateType() + "-" + event.getAggregateId() + "-" + event.getId();
        rocketMQTemplate.syncSend(
                topic,
                MessageBuilder.withPayload(event.getPayload())
                        .setHeader("KEYS", keys)
                        .build());
        log.info("Published outbox event to RocketMQ: id={}, topic={}", event.getId(), topic);
        return true;
    }
}
