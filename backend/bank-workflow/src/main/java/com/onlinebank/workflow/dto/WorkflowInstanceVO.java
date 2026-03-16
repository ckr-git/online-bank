package com.onlinebank.workflow.dto;

import com.onlinebank.workflow.entity.WorkflowAction;
import com.onlinebank.workflow.entity.WorkflowInstance;
import com.onlinebank.workflow.entity.WorkflowTask;
import lombok.Data;

import java.util.List;

@Data
public class WorkflowInstanceVO {
    private WorkflowInstance instance;
    private String definitionName;
    private WorkflowTask currentTask;
    private List<WorkflowTask> tasks;
    private List<WorkflowAction> actions;
}
