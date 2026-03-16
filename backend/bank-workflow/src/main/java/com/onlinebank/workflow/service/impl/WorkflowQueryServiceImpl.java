package com.onlinebank.workflow.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.onlinebank.common.exception.BizException;
import com.onlinebank.common.result.ResultCode;
import com.onlinebank.workflow.dto.TaskVO;
import com.onlinebank.workflow.dto.WorkflowInstanceVO;
import com.onlinebank.workflow.entity.WorkflowAction;
import com.onlinebank.workflow.entity.WorkflowDefinition;
import com.onlinebank.workflow.entity.WorkflowInstance;
import com.onlinebank.workflow.entity.WorkflowTask;
import com.onlinebank.workflow.mapper.WorkflowActionMapper;
import com.onlinebank.workflow.mapper.WorkflowDefinitionMapper;
import com.onlinebank.workflow.mapper.WorkflowInstanceMapper;
import com.onlinebank.workflow.mapper.WorkflowTaskMapper;
import com.onlinebank.workflow.service.WorkflowQueryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class WorkflowQueryServiceImpl implements WorkflowQueryService {

    private static final int TASK_PENDING = 0;

    private final WorkflowDefinitionMapper definitionMapper;
    private final WorkflowInstanceMapper instanceMapper;
    private final WorkflowTaskMapper taskMapper;
    private final WorkflowActionMapper actionMapper;

    @Override
    public Page<TaskVO> getPendingTasks(String role, Long assigneeId, int page, int size) {
        Page<WorkflowTask> taskPage = new Page<>(page, size);
        LambdaQueryWrapper<WorkflowTask> wrapper = new LambdaQueryWrapper<WorkflowTask>()
                .eq(WorkflowTask::getStatus, TASK_PENDING)
                .orderByDesc(WorkflowTask::getCreatedAt);

        if (role != null && !role.isEmpty()) {
            wrapper.eq(WorkflowTask::getAssigneeRole, role);
        }
        if (assigneeId != null) {
            wrapper.eq(WorkflowTask::getAssigneeId, assigneeId);
        }

        taskPage = taskMapper.selectPage(taskPage, wrapper);

        Page<TaskVO> resultPage = new Page<>(page, size, taskPage.getTotal());
        resultPage.setRecords(toTaskVOList(taskPage.getRecords()));
        return resultPage;
    }

    @Override
    public Page<TaskVO> getProcessedTasks(Long operatorId, int page, int size) {
        List<Long> processedTaskIds = actionMapper.selectList(
                new LambdaQueryWrapper<WorkflowAction>()
                        .eq(WorkflowAction::getOperatorId, operatorId)
                        .gt(WorkflowAction::getTaskId, 0L)
                        .select(WorkflowAction::getTaskId))
                .stream()
                .map(WorkflowAction::getTaskId)
                .distinct()
                .toList();

        if (processedTaskIds.isEmpty()) {
            return new Page<>(page, size, 0);
        }

        Page<WorkflowTask> taskPage = new Page<>(page, size);
        taskPage = taskMapper.selectPage(taskPage,
                new LambdaQueryWrapper<WorkflowTask>()
                        .in(WorkflowTask::getId, processedTaskIds)
                        .ne(WorkflowTask::getStatus, TASK_PENDING)
                        .orderByDesc(WorkflowTask::getUpdatedAt));

        Page<TaskVO> resultPage = new Page<>(page, size, taskPage.getTotal());
        resultPage.setRecords(toTaskVOList(taskPage.getRecords()));
        return resultPage;
    }

    @Override
    public WorkflowInstanceVO getInstanceDetail(Long instanceId) {
        WorkflowInstance instance = instanceMapper.selectById(instanceId);
        if (instance == null) {
            throw new BizException(ResultCode.WORKFLOW_INSTANCE_NOT_FOUND);
        }

        WorkflowDefinition definition = definitionMapper.selectById(instance.getDefinitionId());

        List<WorkflowTask> tasks = taskMapper.selectList(
                new LambdaQueryWrapper<WorkflowTask>()
                        .eq(WorkflowTask::getInstanceId, instanceId)
                        .orderByAsc(WorkflowTask::getCreatedAt));

        List<WorkflowAction> actions = actionMapper.selectList(
                new LambdaQueryWrapper<WorkflowAction>()
                        .eq(WorkflowAction::getInstanceId, instanceId)
                        .orderByAsc(WorkflowAction::getCreatedAt));

        WorkflowTask currentTask = tasks.stream()
                .filter(t -> t.getStatus() == TASK_PENDING)
                .findFirst()
                .orElse(null);

        WorkflowInstanceVO vo = new WorkflowInstanceVO();
        vo.setInstance(instance);
        vo.setDefinitionName(definition != null ? definition.getName() : null);
        vo.setCurrentTask(currentTask);
        vo.setTasks(tasks);
        vo.setActions(actions);
        return vo;
    }

    @Override
    public WorkflowInstance getInstanceByBiz(String bizType, String bizId) {
        return instanceMapper.selectOne(
                new LambdaQueryWrapper<WorkflowInstance>()
                        .eq(WorkflowInstance::getBizType, bizType)
                        .eq(WorkflowInstance::getBizId, bizId)
                        .orderByDesc(WorkflowInstance::getCreatedAt)
                        .last("LIMIT 1"));
    }

    @Override
    public List<WorkflowDefinition> listDefinitions() {
        return definitionMapper.selectList(
                new LambdaQueryWrapper<WorkflowDefinition>()
                        .eq(WorkflowDefinition::getStatus, 1)
                        .orderByAsc(WorkflowDefinition::getName));
    }

    private List<TaskVO> toTaskVOList(List<WorkflowTask> tasks) {
        if (tasks.isEmpty()) {
            return List.of();
        }

        Set<Long> instanceIds = tasks.stream()
                .map(WorkflowTask::getInstanceId)
                .collect(Collectors.toSet());
        Map<Long, WorkflowInstance> instanceMap = instanceMapper.selectBatchIds(instanceIds).stream()
                .collect(Collectors.toMap(WorkflowInstance::getId, i -> i));

        Set<Long> definitionIds = instanceMap.values().stream()
                .map(WorkflowInstance::getDefinitionId)
                .collect(Collectors.toSet());
        Map<Long, WorkflowDefinition> defMap = definitionIds.isEmpty()
                ? Collections.emptyMap()
                : definitionMapper.selectBatchIds(definitionIds).stream()
                .collect(Collectors.toMap(WorkflowDefinition::getId, d -> d));

        return tasks.stream().map(task -> {
            TaskVO vo = new TaskVO();
            vo.setTaskId(task.getId());
            vo.setTaskName(task.getTaskName());
            vo.setAssigneeRole(task.getAssigneeRole());
            vo.setAssigneeId(task.getAssigneeId());
            vo.setTaskStatus(task.getStatus());
            vo.setCreatedAt(task.getCreatedAt());
            vo.setInstanceId(task.getInstanceId());

            WorkflowInstance inst = instanceMap.get(task.getInstanceId());
            if (inst != null) {
                vo.setBizType(inst.getBizType());
                vo.setBizId(inst.getBizId());
                vo.setCurrentState(inst.getCurrentState());
                vo.setInitiatorId(inst.getInitiatorId());
                WorkflowDefinition def = defMap.get(inst.getDefinitionId());
                if (def != null) {
                    vo.setDefinitionName(def.getName());
                }
            }
            return vo;
        }).toList();
    }
}
