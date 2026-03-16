package com.onlinebank.common.saga;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.onlinebank.common.outbox.OutboxRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class SagaCoordinator {

    private final SagaInstanceMapper sagaInstanceMapper;
    private final SagaStepMapper sagaStepMapper;
    private final OutboxRepository outboxRepository;
    private final ObjectMapper objectMapper;

    @Transactional
    public SagaInstance start(String sagaType, String bizId, Object payload) {
        SagaDefinition definition = SagaDefinition.fromType(sagaType);
        LocalDateTime now = LocalDateTime.now();
        String payloadJson = toJson(payload);

        SagaInstance instance = new SagaInstance();
        instance.setSagaType(sagaType);
        instance.setBizId(bizId);
        instance.setStatus(SagaInstance.STATUS_RUNNING);
        instance.setCurrentStep(1);
        instance.setTotalSteps(definition.getSteps().size());
        instance.setPayload(payloadJson);
        instance.setCreatedAt(now);
        instance.setUpdatedAt(now);
        sagaInstanceMapper.insertSagaInstance(instance);

        for (SagaDefinition.StepDefinition stepDef : definition.getSteps()) {
            SagaStep step = new SagaStep();
            step.setSagaInstanceId(instance.getId());
            step.setStepOrder(stepDef.getStepOrder());
            step.setStepName(stepDef.getStepName());
            step.setStatus(SagaStep.STATUS_PENDING);
            step.setRequestPayload(payloadJson);
            step.setCreatedAt(now);
            sagaStepMapper.insertSagaStep(step);
        }

        SagaStep firstStep = sagaStepMapper.lockBySagaInstanceAndOrder(instance.getId(), 1);
        sagaStepMapper.markExecuting(firstStep.getId());
        dispatchAction(instance, firstStep, definition.getStep(1));
        log.info("Saga started: type={}, bizId={}, sagaInstanceId={}", sagaType, bizId, instance.getId());
        return instance;
    }

    @Transactional
    public void onStepCompleted(Long sagaInstanceId, Integer stepOrder, Object response) {
        SagaInstance instance = sagaInstanceMapper.lockById(sagaInstanceId);
        if (instance == null || !SagaInstance.STATUS_RUNNING.equals(instance.getStatus())) {
            return;
        }
        if (!stepOrder.equals(instance.getCurrentStep())) {
            log.warn("Ignoring out-of-order saga completion: sagaInstanceId={}, currentStep={}, callbackStep={}",
                    sagaInstanceId, instance.getCurrentStep(), stepOrder);
            return;
        }

        SagaStep step = sagaStepMapper.lockBySagaInstanceAndOrder(sagaInstanceId, stepOrder);
        if (step == null || !SagaStep.STATUS_EXECUTING.equals(step.getStatus())) {
            return;
        }

        String responseJson = toJson(response);
        sagaStepMapper.markCompleted(step.getId(), responseJson, responseJson, LocalDateTime.now());

        if (stepOrder >= instance.getTotalSteps()) {
            sagaInstanceMapper.updateProgress(instance.getId(), SagaInstance.STATUS_COMPLETED, instance.getTotalSteps(), LocalDateTime.now());
            log.info("Saga completed: sagaInstanceId={}", sagaInstanceId);
            return;
        }

        Integer nextStepOrder = stepOrder + 1;
        SagaDefinition definition = SagaDefinition.fromType(instance.getSagaType());
        SagaStep nextStep = sagaStepMapper.lockBySagaInstanceAndOrder(sagaInstanceId, nextStepOrder);
        sagaStepMapper.markExecuting(nextStep.getId());
        sagaInstanceMapper.updateProgress(instance.getId(), SagaInstance.STATUS_RUNNING, nextStepOrder, LocalDateTime.now());
        dispatchAction(instance, nextStep, definition.getStep(nextStepOrder));
    }

    @Transactional
    public void onStepFailed(Long sagaInstanceId, Integer stepOrder, String error) {
        SagaInstance instance = sagaInstanceMapper.lockById(sagaInstanceId);
        if (instance == null || !SagaInstance.STATUS_RUNNING.equals(instance.getStatus())) {
            return;
        }
        if (!stepOrder.equals(instance.getCurrentStep())) {
            log.warn("Ignoring out-of-order saga failure: sagaInstanceId={}, currentStep={}, callbackStep={}",
                    sagaInstanceId, instance.getCurrentStep(), stepOrder);
            return;
        }
        SagaStep step = sagaStepMapper.lockBySagaInstanceAndOrder(sagaInstanceId, stepOrder);
        if (step == null || !SagaStep.STATUS_EXECUTING.equals(step.getStatus())) {
            return;
        }
        sagaStepMapper.markFailed(step.getId(), error, LocalDateTime.now());
        sagaInstanceMapper.updateProgress(instance.getId(), SagaInstance.STATUS_COMPENSATING, stepOrder, LocalDateTime.now());
        compensate(sagaInstanceId);
    }

    @Transactional
    public void compensate(Long sagaInstanceId) {
        SagaInstance instance = sagaInstanceMapper.lockById(sagaInstanceId);
        if (instance == null) {
            return;
        }
        SagaDefinition definition = SagaDefinition.fromType(instance.getSagaType());
        List<SagaStep> completedSteps = sagaStepMapper.findCompletedForCompensation(sagaInstanceId);
        for (SagaStep step : completedSteps) {
            SagaDefinition.StepDefinition stepDef = definition.getStep(step.getStepOrder());
            dispatchCompensation(instance, step, stepDef);
            sagaStepMapper.markCompensated(step.getId(), LocalDateTime.now());
        }
        sagaInstanceMapper.updateProgress(instance.getId(), SagaInstance.STATUS_FAILED, 0, LocalDateTime.now());
        log.warn("Saga compensation completed: sagaInstanceId={}", sagaInstanceId);
    }

    private void dispatchAction(SagaInstance instance, SagaStep step, SagaDefinition.StepDefinition definition) {
        outboxRepository.save(
                "SAGA",
                instance.getId().toString(),
                definition.getActionTopic(),
                Map.of(
                        "sagaInstanceId", instance.getId(),
                        "sagaType", instance.getSagaType(),
                        "bizId", instance.getBizId(),
                        "stepOrder", step.getStepOrder(),
                        "stepName", step.getStepName(),
                        "serviceName", definition.getServiceName(),
                        "payload", step.getRequestPayload(),
                        "compensate", false
                ));
    }

    private void dispatchCompensation(SagaInstance instance, SagaStep step, SagaDefinition.StepDefinition definition) {
        String payload = StringUtils.hasText(step.getCompensatePayload()) ? step.getCompensatePayload() : step.getRequestPayload();
        outboxRepository.save(
                "SAGA",
                instance.getId().toString(),
                definition.getCompensateTopic(),
                Map.of(
                        "sagaInstanceId", instance.getId(),
                        "sagaType", instance.getSagaType(),
                        "bizId", instance.getBizId(),
                        "stepOrder", step.getStepOrder(),
                        "stepName", step.getStepName(),
                        "serviceName", definition.getServiceName(),
                        "payload", payload,
                        "compensate", true
                ));
    }

    private String toJson(Object value) {
        try {
            return objectMapper.writeValueAsString(value == null ? Map.of() : value);
        } catch (JsonProcessingException e) {
            return "{}";
        }
    }
}
