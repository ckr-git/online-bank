package com.onlinebank.reporting.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("t_report_job")
public class ReportJob {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String reportType;
    private String params;
    private String status;
    private String filePath;
    private String errorMessage;
    private Long createdBy;
    private LocalDateTime createdAt;
    private LocalDateTime completedAt;
}
