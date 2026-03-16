package com.onlinebank.account.consumer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.onlinebank.account.service.CreditCardService;
import com.onlinebank.account.service.LoanService;
import com.onlinebank.account.service.TransferService;
import com.onlinebank.common.exception.BizException;
import com.onlinebank.common.idempotency.IdempotencyService;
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
        topic = "WORKFLOW_COMPLETED",
        consumerGroup = "account-workflow-callback-group"
)
public class WorkflowCallbackConsumer implements RocketMQListener<String> {

    private final LoanService loanService;
    private final CreditCardService creditCardService;
    private final TransferService transferService;
    private final IdempotencyService idempotencyService;
    private final ObjectMapper objectMapper;

    @Override
    public void onMessage(String message) {
        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> payload = objectMapper.readValue(message, Map.class);
            String bizType = (String) payload.get("bizType");
            String bizId = (String) payload.get("bizId");
            String state = (String) payload.get("state");

            String idempotencyKey = "WORKFLOW_CALLBACK:" + bizType + ":" + bizId + ":" + state;
            try {
                idempotencyService.check("WORKFLOW_CALLBACK", idempotencyKey);
            } catch (BizException e) {
                if (e.getCode() != 409) {
                    throw e;
                }
                log.debug("Duplicate workflow callback: {}", idempotencyKey);
                return;
            }

            switch (bizType) {
                case "LOAN" -> {
                    if ("APPROVED".equals(state)) loanService.onApproved(bizId);
                    else if ("REJECTED".equals(state)) loanService.onRejected(bizId);
                }
                case "CREDIT_CARD" -> {
                    if ("APPROVED".equals(state)) creditCardService.onApproved(bizId);
                    else if ("REJECTED".equals(state)) creditCardService.onRejected(bizId);
                }
                case "TRANSFER" -> {
                    if ("APPROVED".equals(state)) transferService.onApproved(bizId);
                    else if ("REJECTED".equals(state)) transferService.onRejected(bizId);
                }
                default -> log.warn("Unknown bizType in workflow callback: {}", bizType);
            }

            log.info("Processed workflow callback: bizType={}, bizId={}, state={}", bizType, bizId, state);
        } catch (Exception e) {
            log.error("Failed to process workflow callback: {}", message, e);
            throw new RuntimeException(e);
        }
    }
}
