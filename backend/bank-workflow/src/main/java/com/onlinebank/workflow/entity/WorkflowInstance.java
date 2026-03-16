package com.onlinebank.workflow.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.onlinebank.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_workflow_instance")
public class WorkflowInstance extends BaseEntity {
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;
    private Long definitionId;
    private String bizType;
    private String bizId;
    private String currentState;
    private Long initiatorId;
    private Integer status;
}
