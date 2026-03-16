package com.onlinebank.workflow.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.onlinebank.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_workflow_task")
public class WorkflowTask extends BaseEntity {
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;
    private Long instanceId;
    private String taskName;
    private String assigneeRole;
    private Long assigneeId;
    private Integer status;
    private LocalDateTime dueAt;
}
