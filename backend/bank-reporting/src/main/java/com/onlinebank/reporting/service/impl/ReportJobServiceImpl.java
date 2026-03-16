package com.onlinebank.reporting.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.onlinebank.reporting.dto.ExportRequest;
import com.onlinebank.reporting.dto.ReportJobStatusVO;
import com.onlinebank.reporting.entity.ExportFile;
import com.onlinebank.reporting.entity.ReportJob;
import com.onlinebank.reporting.mapper.ExportFileMapper;
import com.onlinebank.reporting.mapper.ReportJobMapper;
import com.onlinebank.reporting.service.ExportService;
import com.onlinebank.reporting.service.ReportJobService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReportJobServiceImpl implements ReportJobService {

    private final ReportJobMapper reportJobMapper;
    private final ExportFileMapper exportFileMapper;
    private final ExportService exportService;
    private final ObjectMapper objectMapper;

    @Override
    public Long createExportJob(ExportRequest request, Long userId) {
        ReportJob job = new ReportJob();
        job.setReportType(request.getReportType());
        job.setParams(toJson(request.getParams()));
        job.setStatus("PENDING");
        job.setCreatedBy(userId);
        job.setCreatedAt(LocalDateTime.now());
        reportJobMapper.insertJob(job);

        Map<String, Object> params = request.getParams() == null ? Collections.emptyMap() : request.getParams();
        CompletableFuture.runAsync(() -> processJob(job.getId(), request.getReportType(), request.getFormat(), params, userId));
        return job.getId();
    }

    @Override
    public ReportJobStatusVO getJobStatus(Long jobId) {
        ReportJob job = reportJobMapper.selectJobById(jobId);
        if (job == null) {
            return null;
        }
        ReportJobStatusVO vo = new ReportJobStatusVO();
        vo.setJobId(job.getId());
        vo.setStatus(job.getStatus());
        vo.setFilePath(job.getFilePath());
        vo.setErrorMessage(job.getErrorMessage());
        vo.setCompletedAt(job.getCompletedAt());
        return vo;
    }

    @Override
    @Scheduled(cron = "0 0 3 * * ?")
    public void cleanupExpiredFiles() {
        List<ExportFile> expiredFiles = exportFileMapper.selectList(new LambdaQueryWrapper<ExportFile>()
                .le(ExportFile::getExpireAt, LocalDateTime.now()));
        for (ExportFile file : expiredFiles) {
            try {
                Files.deleteIfExists(Path.of(file.getFilePath()));
            } catch (Exception e) {
                log.warn("Failed to delete export file: {}", file.getFilePath(), e);
            }
            exportFileMapper.deleteById(file.getId());
        }
    }

    private void processJob(Long jobId, String reportType, String format, Map<String, Object> params, Long userId) {
        reportJobMapper.updateJobStatus(jobId, "RUNNING", null, null, null);
        try {
            ExportService.ExportResult result = "PDF".equalsIgnoreCase(format)
                    ? exportService.generatePdf(reportType, params)
                    : exportService.generateExcel(reportType, params);

            ExportFile exportFile = new ExportFile();
            exportFile.setUserId(userId);
            exportFile.setReportType(reportType);
            exportFile.setFormat(format.toUpperCase());
            exportFile.setFileName(result.fileName());
            exportFile.setFilePath(result.filePath());
            exportFile.setFileSize(result.fileSize());
            exportFile.setExpireAt(LocalDateTime.now().plusDays(7));
            exportFile.setCreatedAt(LocalDateTime.now());
            exportFileMapper.insert(exportFile);

            reportJobMapper.updateJobStatus(jobId, "COMPLETED", result.filePath(), null, LocalDateTime.now());
        } catch (Exception e) {
            log.error("Failed to process report job: {}", jobId, e);
            reportJobMapper.updateJobStatus(jobId, "FAILED", null, e.getMessage(), LocalDateTime.now());
        }
    }

    private String toJson(Map<String, Object> params) {
        try {
            return objectMapper.writeValueAsString(params == null ? Collections.emptyMap() : params);
        } catch (JsonProcessingException e) {
            return "{}";
        }
    }
}
