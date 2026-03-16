package com.onlinebank.account.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("t_job_execution_log")
public class JobExecutionLog {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String jobName;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String status;
    private Integer processedCount;
    private String errorMsg;
    private LocalDateTime createdAt;
}
