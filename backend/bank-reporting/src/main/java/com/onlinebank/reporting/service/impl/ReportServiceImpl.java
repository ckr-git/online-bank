package com.onlinebank.reporting.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.onlinebank.reporting.dto.*;
import com.onlinebank.reporting.entity.ReportSnapshot;
import com.onlinebank.reporting.mapper.ReportMapper;
import com.onlinebank.reporting.mapper.ReportSnapshotMapper;
import com.onlinebank.reporting.service.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ReportServiceImpl implements ReportService {

    private final ReportMapper reportMapper;
    private final ReportSnapshotMapper reportSnapshotMapper;
    private final ObjectMapper objectMapper;

    @Override
    public DashboardStatsVO getDashboardStats() {
        return reportMapper.getDashboardStats();
    }

    @Override
    public List<TrendPointVO> getTransactionTrend(int days) {
        return reportMapper.getTransactionTrend(LocalDate.now().minusDays(Math.max(days - 1L, 0L)));
    }

    @Override
    public List<TrendPointVO> getAccountGrowth(int days) {
        return reportMapper.getAccountGrowth(LocalDate.now().minusDays(Math.max(days - 1L, 0L)));
    }

    @Override
    public OverdueStatsVO getOverdueStats() {
        return reportMapper.getOverdueStats();
    }

    @Override
    public List<ProductRankVO> getProductRanking() {
        return reportMapper.getProductRanking();
    }

    @Override
    public void snapshotDailyBalance(LocalDate bizDate) {
        List<Map<String, Object>> rows = reportMapper.getDailyBalanceSnapshot();
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("bizDate", bizDate);
        payload.put("accountCount", rows.size());
        payload.put("accounts", rows);
        saveSnapshot("DAILY_BALANCE", bizDate, payload);
    }

    @Override
    public void snapshotTransactionSummary(LocalDate bizDate) {
        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("bizDate", bizDate);
        summary.put("summary", reportMapper.getTransactionSummary(bizDate));
        saveSnapshot("TRANSACTION_SUMMARY", bizDate, summary);
    }

    private void saveSnapshot(String snapshotType, LocalDate bizDate, Object payload) {
        ReportSnapshot snapshot = new ReportSnapshot();
        snapshot.setSnapshotType(snapshotType);
        snapshot.setBizDate(bizDate);
        snapshot.setData(toJson(payload));
        snapshot.setCreatedAt(LocalDateTime.now());
        reportSnapshotMapper.insertSnapshot(snapshot);
    }

    private String toJson(Object payload) {
        try {
            return objectMapper.writeValueAsString(payload);
        } catch (JsonProcessingException e) {
            return "{}";
        }
    }
}
