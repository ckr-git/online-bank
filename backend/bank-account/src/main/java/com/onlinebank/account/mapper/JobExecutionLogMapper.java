package com.onlinebank.account.mapper;

import org.apache.ibatis.annotations.Mapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.onlinebank.account.entity.JobExecutionLog;

@Mapper
public interface JobExecutionLogMapper extends BaseMapper<JobExecutionLog> {
}
