package com.onlinebank.notification.consumer;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.stereotype.Component;

import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
@RocketMQMessageListener(topic = "CARD_APPROVED", consumerGroup = "notification-card-approved-group")
public class CardApprovedConsumer implements RocketMQListener<String> {

    private final NotificationEventRouter router;
    private final ObjectMapper objectMapper;

    @Override
    @SuppressWarnings("unchecked")
    public void onMessage(String message) {
        try {
            Map<String, Object> payload = objectMapper.readValue(message, Map.class);
            router.dispatch("CARD_APPROVED", payload);
        } catch (Exception e) {
            log.error("Failed to process CARD_APPROVED event", e);
            throw new RuntimeException(e);
        }
    }
}
