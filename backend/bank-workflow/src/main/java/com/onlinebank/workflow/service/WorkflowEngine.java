package com.onlinebank.workflow.service;

import com.onlinebank.workflow.entity.WorkflowInstance;

public interface WorkflowEngine {
    WorkflowInstance startWorkflow(String definitionName, String bizType, String bizId, Long initiatorId);
    void approve(Long taskId, Long operatorId, String operatorRoles, String comment);
    void reject(Long taskId, Long operatorId, String operatorRoles, String comment);
    void returnTask(Long taskId, Long operatorId, String operatorRoles, String comment);
    void cancel(Long instanceId, Long operatorId, String comment);
    boolean hasActiveInstance(String bizType, String bizId);
}
