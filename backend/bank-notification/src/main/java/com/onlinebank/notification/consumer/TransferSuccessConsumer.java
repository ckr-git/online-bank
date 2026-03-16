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
@RocketMQMessageListener(topic = "TRANSFER_SUCCESS", consumerGroup = "notification-transfer-group")
public class TransferSuccessConsumer implements RocketMQListener<String> {

    private final NotificationEventRouter router;
    private final ObjectMapper objectMapper;

    @Override
    @SuppressWarnings("unchecked")
    public void onMessage(String message) {
        try {
            Map<String, Object> payload = objectMapper.readValue(message, Map.class);
            router.dispatch("TRANSFER_SUCCESS", payload);
        } catch (Exception e) {
            log.error("Failed to process TRANSFER_SUCCESS event", e);
            throw new RuntimeException(e);
        }
    }
}
