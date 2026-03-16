package com.onlinebank.workflow.service.impl;

import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.onlinebank.common.exception.BizException;
import com.onlinebank.common.outbox.OutboxRepository;
import com.onlinebank.common.result.ResultCode;
import com.onlinebank.workflow.entity.WorkflowAction;
import com.onlinebank.workflow.entity.WorkflowDefinition;
import com.onlinebank.workflow.entity.WorkflowInstance;
import com.onlinebank.workflow.entity.WorkflowTask;
import com.onlinebank.workflow.mapper.WorkflowActionMapper;
import com.onlinebank.workflow.mapper.WorkflowDefinitionMapper;
import com.onlinebank.workflow.mapper.WorkflowInstanceMapper;
import com.onlinebank.workflow.mapper.WorkflowTaskMapper;
import com.onlinebank.workflow.service.WorkflowEngine;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Slf4j
@Service
@RequiredArgsConstructor
public class WorkflowEngineImpl implements WorkflowEngine {

    private static final Set<String> TERMINAL_STATES = Set.of("APPROVED", "REJECTED");
    private static final int STATUS_ACTIVE = 1;
    private static final int STATUS_COMPLETED = 2;
    private static final int STATUS_CANCELLED = 3;
    private static final int TASK_PENDING = 0;
    private static final int TASK_COMPLETED = 1;
    private static final int TASK_REJECTED = 2;
    private static final int TASK_CANCELLED = 3;

    private final WorkflowDefinitionMapper definitionMapper;
    private final WorkflowInstanceMapper instanceMapper;
    private final WorkflowTaskMapper taskMapper;
    private final WorkflowActionMapper actionMapper;
    private final OutboxRepository outboxRepository;
    private final ObjectMapper objectMapper;

    @Override
    @Transactional
    public WorkflowInstance startWorkflow(String definitionName, String bizType, String bizId, Long initiatorId) {
        WorkflowDefinition definition = definitionMapper.selectOne(
                new LambdaQueryWrapper<WorkflowDefinition>()
                        .eq(WorkflowDefinition::getName, definitionName)
                        .eq(WorkflowDefinition::getBizType, bizType)
                        .eq(WorkflowDefinition::getStatus, 1)
                        .orderByDesc(WorkflowDefinition::getVersion)
                        .last("LIMIT 1"));

        if (definition == null) {
            throw new BizException(ResultCode.WORKFLOW_NOT_FOUND);
        }

        WorkflowInstance instance = new WorkflowInstance();
        instance.setId(IdUtil.getSnowflakeNextId());
        instance.setDefinitionId(definition.getId());
        instance.setBizType(bizType);
        instance.setBizId(bizId);
        instance.setCurrentState(definition.getInitialState());
        instance.setInitiatorId(initiatorId);
        instance.setStatus(STATUS_ACTIVE);
        instance.setDeleted(0);
        instanceMapper.insert(instance);

        String initialRole = resolveStateAssigneeRole(definition, definition.getInitialState());
        createTask(instance, definition.getInitialState(), initialRole);

        publishEvent(instance, "WORKFLOW_STARTED", definition.getInitialState(), "START");
        log.info("Workflow started: definition={}, bizType={}, bizId={}, instanceId={}",
                definitionName, bizType, bizId, instance.getId());
        return instance;
    }

    @Override
    @Transactional
    public void approve(Long taskId, Long operatorId, String operatorRoles, String comment) {
        processTask(taskId, operatorId, operatorRoles, "APPROVE", comment);
    }

    @Override
    @Transactional
    public void reject(Long taskId, Long operatorId, String operatorRoles, String comment) {
        processTask(taskId, operatorId, operatorRoles, "REJECT", comment);
    }

    @Override
    @Transactional
    public void returnTask(Long taskId, Long operatorId, String operatorRoles, String comment) {
        processTask(taskId, operatorId, operatorRoles, "RETURN", comment);
    }

    @Override
    @Transactional
    public void cancel(Long instanceId, Long operatorId, String comment) {
        WorkflowInstance instance = instanceMapper.selectById(instanceId);
        if (instance == null) {
            throw new BizException(ResultCode.WORKFLOW_INSTANCE_NOT_FOUND);
        }
        if (instance.getStatus() != STATUS_ACTIVE) {
            throw new BizException(ResultCode.WORKFLOW_INSTANCE_COMPLETED);
        }

        WorkflowTask currentTask = taskMapper.lockPendingByInstanceId(instanceId);
        if (currentTask == null) {
            throw new BizException(ResultCode.WORKFLOW_INSTANCE_COMPLETED);
        }

        currentTask.setStatus(TASK_CANCELLED);
        taskMapper.updateById(currentTask);

        instance.setStatus(STATUS_CANCELLED);
        instance.setCurrentState("CANCELLED");
        instanceMapper.updateById(instance);

        appendAction(currentTask.getId(), instanceId, operatorId, "CANCEL", comment);
        publishEvent(instance, "WORKFLOW_CANCELLED", "CANCELLED", "CANCEL");
        log.info("Workflow cancelled: instanceId={}, operatorId={}", instanceId, operatorId);
    }

    private void processTask(Long taskId, Long operatorId, String operatorRoles, String actionType, String comment) {
        WorkflowTask task = taskMapper.lockById(taskId);
        if (task == null) {
            throw new BizException(ResultCode.WORKFLOW_TASK_NOT_FOUND);
        }
        if (task.getStatus() != TASK_PENDING) {
            throw new BizException(ResultCode.WORKFLOW_TASK_ALREADY_PROCESSED);
        }

        WorkflowInstance instance = instanceMapper.selectById(task.getInstanceId());
        if (instance == null) {
            throw new BizException(ResultCode.WORKFLOW_INSTANCE_NOT_FOUND);
        }
        if (instance.getStatus() != STATUS_ACTIVE) {
            throw new BizException(ResultCode.WORKFLOW_INSTANCE_COMPLETED);
        }

        WorkflowDefinition definition = definitionMapper.selectById(instance.getDefinitionId());
        if (definition == null) {
            throw new BizException(ResultCode.WORKFLOW_NOT_FOUND);
        }

        ensureOperatorAuthorized(task, operatorId, operatorRoles);

        Transition transition = findTransition(definition, instance.getCurrentState(), actionType);
        if (transition == null) {
            throw new BizException(ResultCode.WORKFLOW_INVALID_TRANSITION);
        }

        appendAction(taskId, instance.getId(), operatorId, actionType, comment);

        task.setStatus(resolveTaskStatus(actionType));
        taskMapper.updateById(task);

        instance.setCurrentState(transition.getToState());

        if (TERMINAL_STATES.contains(transition.getToState())) {
            instance.setStatus(STATUS_COMPLETED);
            instanceMapper.updateById(instance);
            publishEvent(instance, "WORKFLOW_COMPLETED", transition.getToState(), actionType);
            log.info("Workflow completed: instanceId={}, state={}", instance.getId(), transition.getToState());
            return;
        }

        instanceMapper.updateById(instance);

        String nextRole = StringUtils.hasText(transition.getAssigneeRole())
                ? transition.getAssigneeRole()
                : resolveStateAssigneeRole(definition, transition.getToState());
        createTask(instance, transition.getToState(), nextRole);
        publishEvent(instance, "WORKFLOW_ADVANCED", transition.getToState(), actionType);

        log.info("Workflow advanced: taskId={}, action={}, from={}, to={}, operatorId={}",
                taskId, actionType, task.getTaskName(), transition.getToState(), operatorId);
    }

    private void createTask(WorkflowInstance instance, String stateName, String assigneeRole) {
        if (!StringUtils.hasText(assigneeRole)) {
            throw new BizException(ResultCode.WORKFLOW_INVALID_TRANSITION);
        }
        WorkflowTask task = new WorkflowTask();
        task.setId(IdUtil.getSnowflakeNextId());
        task.setInstanceId(instance.getId());
        task.setTaskName(stateName);
        task.setAssigneeRole(assigneeRole);
        task.setStatus(TASK_PENDING);
        task.setDeleted(0);
        taskMapper.insert(task);
    }

    private void appendAction(Long taskId, Long instanceId, Long operatorId, String actionType, String comment) {
        WorkflowAction action = new WorkflowAction();
        action.setTaskId(taskId);
        action.setInstanceId(instanceId);
        action.setOperatorId(operatorId);
        action.setActionType(actionType);
        action.setComment(comment);
        action.setCreatedAt(LocalDateTime.now());
        actionMapper.insert(action);
    }

    private Transition findTransition(WorkflowDefinition definition, String currentState, String actionType) {
        return readTransitions(definition.getTransitions()).stream()
                .filter(t -> currentState.equals(t.getFromState()) && actionType.equals(t.getAction()))
                .findFirst()
                .orElse(null);
    }

    private String resolveStateAssigneeRole(WorkflowDefinition definition, String stateName) {
        return readTransitions(definition.getTransitions()).stream()
                .filter(t -> stateName.equals(t.getToState()) && StringUtils.hasText(t.getAssigneeRole()))
                .map(Transition::getAssigneeRole)
                .findFirst()
                .orElse("ROLE_RISK_OFFICER");
    }

    private void ensureOperatorAuthorized(WorkflowTask task, Long operatorId, String operatorRoles) {
        if (task.getAssigneeId() != null && !task.getAssigneeId().equals(operatorId)) {
            throw new BizException(ResultCode.FORBIDDEN);
        }
        if (StringUtils.hasText(task.getAssigneeRole()) && !hasRole(operatorRoles, task.getAssigneeRole())) {
            throw new BizException(ResultCode.FORBIDDEN);
        }
    }

    private boolean hasRole(String operatorRoles, String expectedRole) {
        if (!StringUtils.hasText(operatorRoles)) {
            return false;
        }
        for (String role : operatorRoles.split(",")) {
            if (expectedRole.equals(role.trim())) {
                return true;
            }
        }
        return false;
    }

    private int resolveTaskStatus(String actionType) {
        return switch (actionType) {
            case "REJECT" -> TASK_REJECTED;
            case "CANCEL" -> TASK_CANCELLED;
            default -> TASK_COMPLETED;
        };
    }

    private List<Transition> readTransitions(String transitions) {
        try {
            return objectMapper.readValue(transitions, new TypeReference<>() {});
        } catch (JsonProcessingException e) {
            log.error("Failed to parse workflow transitions", e);
            throw new BizException(ResultCode.SERVER_ERROR);
        }
    }

    private void publishEvent(WorkflowInstance instance, String eventType, String state, String actionType) {
        outboxRepository.save("WORKFLOW", instance.getId().toString(), eventType,
                new WorkflowEvent(instance.getId(), instance.getBizType(), instance.getBizId(), state, actionType));
    }

    @Data
    private static class Transition {
        private String fromState;
        private String action;
        private String toState;
        private String assigneeRole;
    }

    private record WorkflowEvent(Long instanceId, String bizType, String bizId, String state, String actionType) {}

    @Override
    public boolean hasActiveInstance(String bizType, String bizId) {
        return instanceMapper.selectCount(
                new LambdaQueryWrapper<WorkflowInstance>()
                        .eq(WorkflowInstance::getBizType, bizType)
                        .eq(WorkflowInstance::getBizId, bizId)
                        .eq(WorkflowInstance::getStatus, STATUS_ACTIVE)
        ) > 0;
    }
}
