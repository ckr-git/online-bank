package com.onlinebank.reporting.service;

import com.onlinebank.reporting.dto.ExportRequest;
import com.onlinebank.reporting.dto.ReportJobStatusVO;

public interface ReportJobService {
    Long createExportJob(ExportRequest request, Long userId);
    ReportJobStatusVO getJobStatus(Long jobId);
    void cleanupExpiredFiles();
}
