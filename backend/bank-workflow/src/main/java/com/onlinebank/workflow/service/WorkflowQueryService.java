package com.onlinebank.workflow.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.onlinebank.workflow.dto.TaskVO;
import com.onlinebank.workflow.dto.WorkflowInstanceVO;
import com.onlinebank.workflow.entity.WorkflowDefinition;
import com.onlinebank.workflow.entity.WorkflowInstance;

import java.util.List;

public interface WorkflowQueryService {
    Page<TaskVO> getPendingTasks(String role, Long assigneeId, int page, int size);
    Page<TaskVO> getProcessedTasks(Long operatorId, int page, int size);
    WorkflowInstanceVO getInstanceDetail(Long instanceId);
    WorkflowInstance getInstanceByBiz(String bizType, String bizId);
    List<WorkflowDefinition> listDefinitions();
}
