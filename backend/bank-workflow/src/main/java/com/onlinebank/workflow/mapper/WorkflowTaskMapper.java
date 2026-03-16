package com.onlinebank.workflow.mapper;

import org.apache.ibatis.annotations.Mapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.onlinebank.workflow.entity.WorkflowTask;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface WorkflowTaskMapper extends BaseMapper<WorkflowTask> {

    @Select("SELECT * FROM t_workflow_task WHERE id = #{id} AND deleted = 0 FOR UPDATE")
    WorkflowTask lockById(@Param("id") Long id);

    @Select("SELECT * FROM t_workflow_task WHERE instance_id = #{instanceId} AND status = 0 AND deleted = 0 ORDER BY created_at ASC LIMIT 1 FOR UPDATE")
    WorkflowTask lockPendingByInstanceId(@Param("instanceId") Long instanceId);
}
