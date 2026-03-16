package com.onlinebank.account.job;

import com.onlinebank.account.entity.JobExecutionLog;
import com.onlinebank.account.mapper.JobExecutionLogMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDateTime;

@Slf4j
public abstract class AbstractScheduledJob {

    @Autowired
    private JobExecutionLogMapper jobLogMapper;

    protected JobExecutionLog startLog(String jobName) {
        JobExecutionLog logEntry = new JobExecutionLog();
        logEntry.setJobName(jobName);
        logEntry.setStartTime(LocalDateTime.now());
        logEntry.setStatus("RUNNING");
        logEntry.setProcessedCount(0);
        logEntry.setCreatedAt(LocalDateTime.now());
        jobLogMapper.insert(logEntry);
        log.info("Job started: {}", jobName);
        return logEntry;
    }

    protected void completeLog(JobExecutionLog logEntry, int processedCount) {
        logEntry.setEndTime(LocalDateTime.now());
        logEntry.setStatus("SUCCESS");
        logEntry.setProcessedCount(processedCount);
        jobLogMapper.updateById(logEntry);
        log.info("Job completed: {}, processed: {}", logEntry.getJobName(), processedCount);
    }

    protected void failLog(JobExecutionLog logEntry, String errorMsg) {
        logEntry.setEndTime(LocalDateTime.now());
        logEntry.setStatus("FAILED");
        logEntry.setErrorMsg(errorMsg != null && errorMsg.length() > 2000 ? errorMsg.substring(0, 2000) : errorMsg);
        jobLogMapper.updateById(logEntry);
        log.error("Job failed: {}, error: {}", logEntry.getJobName(), errorMsg);
    }
}
