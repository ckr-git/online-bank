package com.onlinebank.workflow.mapper;

import org.apache.ibatis.annotations.Mapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.onlinebank.workflow.entity.WorkflowAction;

@Mapper
public interface WorkflowActionMapper extends BaseMapper<WorkflowAction> {
}
