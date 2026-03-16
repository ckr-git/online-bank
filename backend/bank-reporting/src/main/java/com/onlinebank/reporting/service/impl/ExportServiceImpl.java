package com.onlinebank.reporting.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.lowagie.text.Document;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.onlinebank.reporting.service.ExportService;
import com.onlinebank.reporting.service.ReportService;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.FileOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
@RequiredArgsConstructor
public class ExportServiceImpl implements ExportService {

    private static final DateTimeFormatter TS_FMT = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    private final ReportService reportService;
    private final ObjectMapper objectMapper;

    @Override
    public ExportResult generateExcel(String reportType, Map<String, Object> params) {
        JsonNode data = objectMapper.valueToTree(loadReportData(reportType, params));
        String fileName = reportType.toLowerCase() + "_" + LocalDateTime.now().format(TS_FMT) + ".xlsx";
        Path outputPath = resolveOutputPath(fileName);

        try (SXSSFWorkbook workbook = new SXSSFWorkbook(100);
             FileOutputStream out = new FileOutputStream(outputPath.toFile())) {
            Sheet sheet = workbook.createSheet("Report");
            writeNodeToSheet(sheet, data);
            workbook.write(out);
            workbook.dispose();
        } catch (Exception e) {
            throw new IllegalStateException("Failed to generate excel", e);
        }

        return new ExportResult(fileName, outputPath.toString(), fileSize(outputPath));
    }

    @Override
    public ExportResult generatePdf(String reportType, Map<String, Object> params) {
        JsonNode data = objectMapper.valueToTree(loadReportData(reportType, params));
        String fileName = reportType.toLowerCase() + "_" + LocalDateTime.now().format(TS_FMT) + ".pdf";
        Path outputPath = resolveOutputPath(fileName);

        Document document = new Document();
        try (FileOutputStream out = new FileOutputStream(outputPath.toFile())) {
            PdfWriter.getInstance(document, out);
            document.open();
            document.add(new Paragraph("Report Type: " + reportType));
            document.add(new Paragraph("Generated At: " + LocalDateTime.now()));
            document.add(new Paragraph(" "));
            writeNodeToPdf(document, data);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to generate pdf", e);
        } finally {
            document.close();
        }

        return new ExportResult(fileName, outputPath.toString(), fileSize(outputPath));
    }

    private Object loadReportData(String reportType, Map<String, Object> params) {
        Map<String, Object> requestParams = params == null ? Collections.emptyMap() : params;
        return switch (reportType.toUpperCase(Locale.ROOT)) {
            case "DASHBOARD_STATS" -> reportService.getDashboardStats();
            case "TRANSACTION_TREND" -> reportService.getTransactionTrend(getInt(requestParams, "days", 30));
            case "ACCOUNT_GROWTH" -> reportService.getAccountGrowth(getInt(requestParams, "days", 30));
            case "OVERDUE_STATS" -> reportService.getOverdueStats();
            case "PRODUCT_RANKING" -> reportService.getProductRanking();
            default -> throw new IllegalArgumentException("Unsupported report type: " + reportType);
        };
    }

    private void writeNodeToSheet(Sheet sheet, JsonNode data) {
        int rowNum = 0;
        if (data.isArray() && !data.isEmpty() && data.get(0).isObject()) {
            JsonNode first = data.get(0);
            List<String> headers = new ArrayList<>();
            first.fieldNames().forEachRemaining(headers::add);
            Row headerRow = sheet.createRow(rowNum++);
            for (int i = 0; i < headers.size(); i++) {
                headerRow.createCell(i).setCellValue(headers.get(i));
            }
            for (JsonNode item : data) {
                Row row = sheet.createRow(rowNum++);
                for (int i = 0; i < headers.size(); i++) {
                    row.createCell(i).setCellValue(stringValue(item.get(headers.get(i))));
                }
            }
        } else if (data.isObject()) {
            Iterator<Map.Entry<String, JsonNode>> fields = data.fields();
            while (fields.hasNext()) {
                Map.Entry<String, JsonNode> entry = fields.next();
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(entry.getKey());
                row.createCell(1).setCellValue(stringValue(entry.getValue()));
            }
        }
    }

    private void writeNodeToPdf(Document document, JsonNode data) throws Exception {
        if (data.isArray() && !data.isEmpty() && data.get(0).isObject()) {
            JsonNode first = data.get(0);
            List<String> headers = new ArrayList<>();
            first.fieldNames().forEachRemaining(headers::add);
            PdfPTable table = new PdfPTable(headers.size());
            for (String header : headers) {
                table.addCell(header);
            }
            for (JsonNode item : data) {
                for (String header : headers) {
                    table.addCell(stringValue(item.get(header)));
                }
            }
            document.add(table);
        } else if (data.isObject()) {
            PdfPTable table = new PdfPTable(2);
            Iterator<Map.Entry<String, JsonNode>> fields = data.fields();
            while (fields.hasNext()) {
                Map.Entry<String, JsonNode> entry = fields.next();
                table.addCell(entry.getKey());
                table.addCell(stringValue(entry.getValue()));
            }
            document.add(table);
        }
    }

    private Path resolveOutputPath(String fileName) {
        try {
            Path dir = Path.of(System.getProperty("java.io.tmpdir"), "onlinebank", "reporting");
            Files.createDirectories(dir);
            return dir.resolve(fileName);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to prepare output path", e);
        }
    }

    private long fileSize(Path path) {
        try { return Files.size(path); } catch (Exception e) { return 0L; }
    }

    private String stringValue(JsonNode node) {
        if (node == null || node.isNull()) return "";
        if (node.isValueNode()) return node.asText();
        return node.toString();
    }

    private int getInt(Map<String, Object> params, String key, int defaultValue) {
        Object value = params.get(key);
        if (value == null) return defaultValue;
        if (value instanceof Number number) return number.intValue();
        try { return Integer.parseInt(String.valueOf(value)); } catch (NumberFormatException ex) { return defaultValue; }
    }
}
