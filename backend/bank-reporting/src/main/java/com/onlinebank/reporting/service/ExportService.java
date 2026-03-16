package com.onlinebank.reporting.service;

import java.util.Map;

public interface ExportService {
    ExportResult generateExcel(String reportType, Map<String, Object> params);
    ExportResult generatePdf(String reportType, Map<String, Object> params);
    record ExportResult(String fileName, String filePath, long fileSize) {}
}
