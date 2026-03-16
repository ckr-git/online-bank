package com.onlinebank.workflow.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class TaskVO {
    private Long taskId;
    private String taskName;
    private String assigneeRole;
    private Long assigneeId;
    private Integer taskStatus;
    private LocalDateTime createdAt;
    private Long instanceId;
    private String bizType;
    private String bizId;
    private String currentState;
    private String definitionName;
    private Long initiatorId;
}
