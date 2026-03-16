package com.onlinebank.workflow.controller;

import com.onlinebank.common.audit.Audited;
import com.onlinebank.common.exception.BizException;
import com.onlinebank.common.result.Result;
import com.onlinebank.common.result.ResultCode;
import com.onlinebank.workflow.dto.StartWorkflowRequest;
import com.onlinebank.workflow.dto.WorkflowActionRequest;
import com.onlinebank.workflow.entity.WorkflowInstance;
import com.onlinebank.workflow.service.WorkflowEngine;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/workflow")
@RequiredArgsConstructor
public class WorkflowController {

    private final WorkflowEngine workflowEngine;

    @PostMapping("/start")
    public Result<WorkflowInstance> start(@RequestBody @Valid StartWorkflowRequest request,
                                          @RequestHeader("X-User-Type") String userType) {
        ensureAdmin(userType);
        WorkflowInstance instance = workflowEngine.startWorkflow(
                request.getDefinitionName(),
                request.getBizType(),
                request.getBizId(),
                request.getInitiatorId());
        return Result.success(instance);
    }

    @Audited(action = "WORKFLOW_APPROVE", resourceType = "WORKFLOW_TASK")
    @PostMapping("/approve")
    public Result<Void> approve(@RequestBody @Valid WorkflowActionRequest request,
                                @RequestHeader("X-User-Id") Long operatorId,
                                @RequestHeader("X-User-Type") String userType,
                                @RequestHeader("X-User-Roles") String roles) {
        ensureAdmin(userType);
        workflowEngine.approve(request.getTaskId(), operatorId, roles, request.getComment());
        return Result.success();
    }

    @Audited(action = "WORKFLOW_REJECT", resourceType = "WORKFLOW_TASK")
    @PostMapping("/reject")
    public Result<Void> reject(@RequestBody @Valid WorkflowActionRequest request,
                               @RequestHeader("X-User-Id") Long operatorId,
                               @RequestHeader("X-User-Type") String userType,
                               @RequestHeader("X-User-Roles") String roles) {
        ensureAdmin(userType);
        workflowEngine.reject(request.getTaskId(), operatorId, roles, request.getComment());
        return Result.success();
    }

    @Audited(action = "WORKFLOW_RETURN", resourceType = "WORKFLOW_TASK")
    @PostMapping("/return")
    public Result<Void> returnTask(@RequestBody @Valid WorkflowActionRequest request,
                                   @RequestHeader("X-User-Id") Long operatorId,
                                   @RequestHeader("X-User-Type") String userType,
                                   @RequestHeader("X-User-Roles") String roles) {
        ensureAdmin(userType);
        workflowEngine.returnTask(request.getTaskId(), operatorId, roles, request.getComment());
        return Result.success();
    }

    @Audited(action = "WORKFLOW_CANCEL", resourceType = "WORKFLOW_INSTANCE")
    @PostMapping("/cancel/{instanceId}")
    public Result<Void> cancel(@PathVariable Long instanceId,
                               @RequestHeader("X-User-Id") Long operatorId,
                               @RequestHeader("X-User-Type") String userType,
                               @RequestParam(required = false) String comment) {
        ensureAdmin(userType);
        workflowEngine.cancel(instanceId, operatorId, comment);
        return Result.success();
    }

    private void ensureAdmin(String userType) {
        if (!"ADMIN".equalsIgnoreCase(userType)) {
            throw new BizException(ResultCode.FORBIDDEN);
        }
    }
}
