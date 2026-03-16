package com.onlinebank.workflow.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class WorkflowActionRequest {
    @NotNull(message = "任务ID不能为空")
    private Long taskId;

    @NotBlank(message = "操作类型不能为空")
    private String actionType;

    private String comment;
}
