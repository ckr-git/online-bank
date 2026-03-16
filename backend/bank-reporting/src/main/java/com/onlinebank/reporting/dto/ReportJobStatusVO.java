package com.onlinebank.reporting.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ReportJobStatusVO {
    private Long jobId;
    private String status;
    private String filePath;
    private String errorMessage;
    private LocalDateTime completedAt;
}
