package com.onlinebank.common.saga;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class SagaStepDispatcher {

    private final SagaCoordinator sagaCoordinator;
    private final ObjectMapper objectMapper;

    @SuppressWarnings("unchecked")
    public void dispatch(SagaEventListener handler, String message) {
        try {
            Map<String, Object> envelope = objectMapper.readValue(message, Map.class);
            Long sagaInstanceId = ((Number) envelope.get("sagaInstanceId")).longValue();
            Integer stepOrder = ((Number) envelope.get("stepOrder")).intValue();
            Object compensateFlag = envelope.get("compensate");
            boolean isCompensate = Boolean.TRUE.equals(compensateFlag);

            String payloadStr = envelope.get("payload") instanceof String
                    ? (String) envelope.get("payload")
                    : objectMapper.writeValueAsString(envelope.get("payload"));
            Map<String, Object> payload = objectMapper.readValue(payloadStr, Map.class);

            if (isCompensate) {
                Map<String, Object> result = handler.compensate(sagaInstanceId, stepOrder, payload);
                log.info("Saga step compensated: sagaInstanceId={}, step={}, handler={}",
                        sagaInstanceId, stepOrder, handler.stepName());
            } else {
                Map<String, Object> result = handler.execute(sagaInstanceId, stepOrder, payload);
                sagaCoordinator.onStepCompleted(sagaInstanceId, stepOrder, result);
                log.info("Saga step completed: sagaInstanceId={}, step={}, handler={}",
                        sagaInstanceId, stepOrder, handler.stepName());
            }
        } catch (Exception e) {
            try {
                Map<String, Object> envelope = objectMapper.readValue(message, Map.class);
                Long sagaInstanceId = ((Number) envelope.get("sagaInstanceId")).longValue();
                Integer stepOrder = ((Number) envelope.get("stepOrder")).intValue();
                sagaCoordinator.onStepFailed(sagaInstanceId, stepOrder, e.getMessage());
            } catch (Exception inner) {
                log.error("Failed to report saga step failure", inner);
            }
            log.error("Saga step failed: handler={}", handler.stepName(), e);
        }
    }
}
