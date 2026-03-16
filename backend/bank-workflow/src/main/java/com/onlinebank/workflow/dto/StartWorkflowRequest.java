package com.onlinebank.workflow.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class StartWorkflowRequest {
    @NotBlank(message = "流程定义名称不能为空")
    private String definitionName;

    @NotBlank(message = "业务类型不能为空")
    private String bizType;

    @NotBlank(message = "业务ID不能为空")
    private String bizId;

    @NotNull(message = "发起人ID不能为空")
    private Long initiatorId;
}
