package com.onlinebank.common.outbox;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class OutboxRepository {

    private final OutboxEventMapper outboxEventMapper;
    private final ObjectMapper objectMapper;

    public void save(OutboxEvent event) {
        outboxEventMapper.insert(event);
        log.debug("Saved outbox event: type={}, aggregateId={}",
                event.getEventType(), event.getAggregateId());
    }

    public <T> void save(String aggregateType, String aggregateId,
                         String eventType, T payload) {
        String json;
        try {
            json = objectMapper.writeValueAsString(payload);
        } catch (JsonProcessingException e) {
            log.error("Failed to serialize outbox event payload", e);
            json = "{}";
        }
        save(OutboxEvent.create(aggregateType, aggregateId, eventType, json));
    }
}
