package com.onlinebank.workflow.consumer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.onlinebank.common.exception.BizException;
import com.onlinebank.common.idempotency.IdempotencyService;
import com.onlinebank.workflow.service.WorkflowEngine;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.stereotype.Component;

import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
@RocketMQMessageListener(
        topic = "WORKFLOW_START_REQUEST",
        consumerGroup = "workflow-start-group"
)
public class WorkflowStartConsumer implements RocketMQListener<String> {

    private final WorkflowEngine workflowEngine;
    private final ObjectMapper objectMapper;
    private final IdempotencyService idempotencyService;

    @Override
    @SuppressWarnings("unchecked")
    public void onMessage(String message) {
        try {
            Map<String, Object> payload = objectMapper.readValue(message, Map.class);
            String definitionName = (String) payload.get("definitionName");
            String bizType = (String) payload.get("bizType");
            String bizId = (String) payload.get("bizId");
            Long initiatorId = ((Number) payload.get("initiatorId")).longValue();

            String idempotencyKey = "WORKFLOW_START:" + definitionName + ":" + bizType + ":" + bizId;
            try {
                idempotencyService.check("WORKFLOW_START", idempotencyKey);
            } catch (BizException e) {
                if (e.getCode() != 409) {
                    throw e;
                }
                log.debug("Duplicate workflow start ignored: {}", idempotencyKey);
                return;
            }

            if (workflowEngine.hasActiveInstance(bizType, bizId)) {
                log.info("Active workflow instance already exists for bizType={}, bizId={}", bizType, bizId);
                return;
            }

            workflowEngine.startWorkflow(definitionName, bizType, bizId, initiatorId);
            log.info("Workflow started: definition={}, bizType={}, bizId={}", definitionName, bizType, bizId);
        } catch (Exception e) {
            log.error("Failed to start workflow from MQ: {}", message, e);
            throw new RuntimeException(e);
        }
    }
}
